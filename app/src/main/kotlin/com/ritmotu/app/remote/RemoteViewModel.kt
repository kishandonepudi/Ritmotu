package com.ritmotu.app.remote

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ritmotu.core.data.connection.ConnectionError
import com.ritmotu.core.data.connection.ConnectionState
import com.ritmotu.core.data.connection.RemoteKey
import com.ritmotu.core.data.connection.TvConnection
import com.ritmotu.core.data.connection.TvPlatform
import com.ritmotu.core.discovery.DiscoveredTv
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** One queued input for the TV. [Typed.toString] hides the text, which must never be logged. */
private sealed interface Input {
    data class Key(val key: RemoteKey) : Input

    class Typed(val text: String) : Input {
        override fun toString() = "Typed(${text.length} chars)"
    }
}

/** Pairing dialog state: [awaitingCode] once the TV shows its code; [error] from the last step. */
data class PairingUi(val awaitingCode: Boolean, val error: ConnectionError? = null)

data class RemoteUiState(
    val tvName: String? = null,
    /** [SavedTv.id] of the TV in use, so the TV list can mark it. */
    val currentId: String? = null,
    val connection: ConnectionState = ConnectionState.Disconnected,
    /** The TV list (home screen) is showing and scanning. */
    val pickerOpen: Boolean = false,
    val scanning: Boolean = false,
    val found: List<DiscoveredTv> = emptyList(),
    val saved: List<SavedTv> = emptyList(),
    val pairing: PairingUi? = null,
    val platform: TvPlatform? = null,
    /** Name of the Fire TV whose setup steps (F4) are on screen, waiting for the user to continue. */
    val fireSetup: String? = null,
    /** A dropped session is being retried with backoff (ADR-0004). */
    val reconnecting: Boolean = false
)

/** Drives the remote screen: pick a TV (F1/F2), pair (F3), send keys (F5) and text (F7), reconnect the last TV (F8). */
@Suppress("TooManyFunctions") // One public handler per UI event of the remote screen.
@HiltViewModel
class RemoteViewModel @Inject constructor(
    private val gateway: TvGateway,
    private val store: SavedTvStore,
    private val backoff: Backoff,
    private val session: ActiveSession
) : ViewModel() {
    private val mutableUi = MutableStateFlow(RemoteUiState())
    val ui: StateFlow<RemoteUiState> = mutableUi.asStateFlow()

    private var current: SavedTv? = null
    private var pendingFire: SavedTv? = null
    private var connection: TvConnection? = null
    private var sessionJob: Job? = null
    private var scanJob: Job? = null

    private val foreground = MutableStateFlow(true)

    /** Reconnects run only with a LAN and a visible screen (ADR-0004). */
    private val canRetry: StateFlow<Boolean> =
        combine(gateway.lanAvailable(), foreground) { lan, visible -> lan && visible }
            .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    // One consumer, so keys and text reach the TV in the order they were given.
    private val keys = Channel<Input>(KEY_BUFFER, BufferOverflow.DROP_OLDEST)

    init {
        viewModelScope.launch {
            for (input in keys) {
                // Input while not connected is dropped, not queued (ADR-0004).
                val c = connection
                if (c?.state?.value != ConnectionState.Connected) continue
                try {
                    when (input) {
                        is Input.Key -> c.send(input.key)
                        is Input.Typed -> c.sendText(input.text)
                    }
                } catch (expected: IllegalArgumentException) {
                    // type() already removes what the protocols reject; one bad input must not stop the queue.
                }
            }
        }
        store.last()?.let(::open)
    }

    fun openPicker() {
        scanJob?.cancel()
        mutableUi.update { it.copy(pickerOpen = true, scanning = true, found = emptyList(), saved = store.all()) }
        scanJob = viewModelScope.launch {
            gateway.scan()
                .onCompletion { mutableUi.update { it.copy(scanning = false) } }
                .collect { list -> mutableUi.update { it.copy(found = list) } }
        }
    }

    fun closePicker() {
        scanJob?.cancel()
        mutableUi.update { it.copy(pickerOpen = false, scanning = false) }
    }

    /** A saved TV: already set up, so it connects at once (no Fire TV steps again). */
    fun chooseSaved(tv: SavedTv) {
        closePicker()
        // Tapping the TV already in use just goes back to the remote; reconnecting would drop the session.
        if (current?.id == tv.id && mutableUi.value.connection == ConnectionState.Connected) return
        cancelFireSetup()
        store.save(tv)
        open(tv)
    }

    /** Forget device (F11): removes it and its pin. Disconnects first if it is the current TV. */
    fun forget(tv: SavedTv) {
        if (current?.id == tv.id) {
            sessionJob?.cancel()
            gateway.cancelPairing()
            connection?.let { c ->
                session.clear(c)
                viewModelScope.launch { c.disconnect() }
            }
            connection = null
            current = null
            mutableUi.update {
                it.copy(
                    tvName = null,
                    currentId = null,
                    platform = null,
                    pairing = null,
                    reconnecting = false,
                    connection = ConnectionState.Disconnected
                )
            }
        }
        gateway.forget(tv)
        store.remove(tv.id)
        mutableUi.update { it.copy(saved = store.all()) }
    }

    /** The user's own name for a saved TV. Blank goes back to the name the TV announced. */
    fun rename(tv: SavedTv, nickname: String) {
        val clean = nickname.filterNot(Char::isISOControl).trim().take(MAX_NICKNAME).ifEmpty { null }
        store.rename(tv.id, clean)
        val saved = store.all()
        mutableUi.update {
            it.copy(
                saved = saved,
                tvName = if (current?.id == tv.id) clean ?: tv.name else it.tvName
            )
        }
    }

    /** Clear all data (F11, D-013). The system wipes app data and closes the app. */
    fun clearAllData() {
        sessionJob?.cancel()
        gateway.cancelPairing()
        // If the system refuses the wipe, resume the session instead of leaving a dead screen.
        if (!gateway.clearAllData()) current?.let(::open)
    }

    fun choose(tv: DiscoveredTv) = choose(tv.name, tv.host, tv.platform)

    /** Manual IP entry (F2). Returns false, and does nothing, for an address that is not an IPv4 literal. */
    fun chooseManual(host: String, platform: TvPlatform): Boolean {
        val trimmed = host.trim()
        if (!IPV4.matches(trimmed)) return false
        choose(trimmed, trimmed, platform)
        return true
    }

    /** The user read the Fire TV setup steps (F4) and wants to connect. */
    fun confirmFireSetup() {
        val tv = pendingFire ?: return
        pendingFire = null
        mutableUi.update { it.copy(fireSetup = null) }
        store.save(tv)
        open(tv)
    }

    fun cancelFireSetup() {
        pendingFire = null
        mutableUi.update { it.copy(fireSetup = null) }
    }

    fun press(key: RemoteKey) {
        keys.trySend(Input.Key(key))
    }

    /** Keyboard text (F7). Control characters are removed; both protocols reject them. Never logged. */
    fun type(text: String) {
        val clean = text.filterNot(Char::isISOControl).take(MAX_TEXT).dropLastWhile(Char::isHighSurrogate)
        if (clean.isNotBlank()) keys.trySend(Input.Typed(clean))
    }

    fun reconnect() {
        current?.let(::open)
    }

    /** The screen became visible or hidden. Hidden pauses reconnects; visible again retries at once. */
    fun setForeground(visible: Boolean) {
        foreground.value = visible
    }

    fun submitCode(code: String) {
        val tv = current ?: return
        val c = connection
        viewModelScope.launch {
            val error = gateway.submitCode(tv.id, code.trim().uppercase())
            // The user may have switched TVs meanwhile: a late answer for the old one is ignored.
            if (current !== tv) return@launch
            when (error) {
                null -> {
                    mutableUi.update { it.copy(pairing = null) }
                    c?.connect()
                }

                // A wrong code keeps the session open, so the user can type it again.
                ConnectionError.PAIRING_REJECTED -> mutableUi.update { it.copy(pairing = PairingUi(true, error)) }

                else -> mutableUi.update { it.copy(pairing = PairingUi(false, error)) }
            }
        }
    }

    fun retryPairing() {
        current?.let(::startPairing)
    }

    fun cancelPairing() {
        gateway.cancelPairing()
        val c = connection
        // If we never connected, drop the session and return to the picker instead of leaving a useless remote screen.
        if (c?.state?.value != ConnectionState.Connected) {
            sessionJob?.cancel()
            c?.let { viewModelScope.launch { it.disconnect() } }
            connection = null
            current = null
            mutableUi.update {
                it.copy(
                    tvName = null,
                    currentId = null,
                    platform = null,
                    pairing = null,
                    reconnecting = false,
                    connection = ConnectionState.Disconnected,
                    pickerOpen = true,
                    scanning = true
                )
            }
            // Start scanning immediately
            scanJob?.cancel()
            scanJob = viewModelScope.launch {
                gateway.scan()
                    .onCompletion { mutableUi.update { it.copy(scanning = false) } }
                    .collect { list -> mutableUi.update { it.copy(found = list) } }
            }
        } else {
            mutableUi.update { it.copy(pairing = null) }
        }
    }

    override fun onCleared() {
        gateway.cancelPairing()
        val c = connection ?: return
        session.clear(c)
        // viewModelScope is already cancelled here; the close must still run.
        CoroutineScope(Dispatchers.IO + NonCancellable).launch { c.disconnect() }
    }

    private fun choose(name: String, host: String, platform: TvPlatform) {
        closePicker()
        val id = store.idFor(host, platform)
        val nickname = store.all().firstOrNull { it.id == id }?.nickname
        val tv = SavedTv(id, name, host, platform, nickname)
        if (platform == TvPlatform.FIRE_TV) {
            // ADB debugging must be on first, and the user must see the no-encryption warning (spec).
            pendingFire = tv
            mutableUi.update { it.copy(fireSetup = tv.label) }
            return
        }
        cancelFireSetup()
        store.save(tv)
        open(tv)
    }

    private fun open(tv: SavedTv) {
        val previous = connection
        sessionJob?.cancel()
        gateway.cancelPairing()
        // Its own job, not the session job: a quick switch to a third TV must not cancel this close.
        previous?.let { p ->
            session.clear(p)
            viewModelScope.launch { p.disconnect() }
        }
        // Keys still queued were meant for the old TV.
        do {
            val drained = keys.tryReceive().isSuccess
        } while (drained)
        current = tv
        val c = gateway.connection(tv)
        connection = c
        backoff.reset()
        val label = labelFor(tv)
        mutableUi.update {
            it.copy(
                tvName = label,
                currentId = tv.id,
                platform = tv.platform,
                pairing = null,
                reconnecting = false,
                connection = ConnectionState.Connecting
            )
        }
        sessionJob = viewModelScope.launch {
            launch {
                c.state.collect { s ->
                    if (s == ConnectionState.Connected) backoff.reset()
                    // Lets the widget and tile reuse this session (F9) only while it is up.
                    if (s == ConnectionState.Connected) session.publish(tv.id, c) else session.clear(c)
                    // Still reconnecting while a retry is pending or running; any other outcome ends it.
                    val retrying = s == ConnectionState.Connecting || (s is ConnectionState.Error && s.reason in RETRY)
                    mutableUi.update { it.copy(connection = s, reconnecting = it.reconnecting && retrying) }
                    if (s == ConnectionState.PairingRequired && mutableUi.value.pairing == null) startPairing(tv)
                }
            }
            c.connect()
            // A TV never reached (e.g. a mistyped address) is not retried: the user sees the error and
            // retries by hand. Retries start once the TV was reached: Connected, or a lost connection.
            c.state.first {
                it == ConnectionState.Connected ||
                    (it is ConnectionState.Error && it.reason == ConnectionError.CONNECTION_LOST)
            }
            while (true) {
                // Waits for a drop worth retrying. Errors outside RETRY (pairing, access, TLS pin) never retry.
                c.state.first { it is ConnectionState.Error && it.reason in RETRY }
                mutableUi.update { it.copy(reconnecting = true) }
                waitToRetry(backoff.next())
                c.connect()
            }
        }
    }

    /** Waits [delayMs]; while paused (no LAN or hidden) waits for the pause to end, then goes at once. */
    private suspend fun waitToRetry(delayMs: Long) {
        if (!canRetry.value) {
            canRetry.first { it }
            return
        }
        val pausedMidway = withTimeoutOrNull(delayMs) { canRetry.first { !it } } != null
        if (pausedMidway) canRetry.first { it }
    }

    // A rename since [tv] was read is in the store, not in [tv].
    private fun labelFor(tv: SavedTv) = store.all().firstOrNull { it.id == tv.id }?.label ?: tv.label

    private fun startPairing(tv: SavedTv) {
        mutableUi.update { it.copy(pairing = PairingUi(awaitingCode = false)) }
        viewModelScope.launch {
            val error = gateway.startPairing(tv.host)
            if (current === tv) {
                mutableUi.update { it.copy(pairing = PairingUi(awaitingCode = error == null, error = error)) }
            }
        }
    }

    private companion object {
        val IPV4 = Regex("""^((25[0-5]|2[0-4]\d|1?\d?\d)\.){3}(25[0-5]|2[0-4]\d|1?\d?\d)$""")

        /** Keys queued while a send is in flight; older ones are dropped first (ADR-0004: stale keys are worse). */
        const val KEY_BUFFER = 8

        /** The shorter of the two protocol limits (both are 500). */
        const val MAX_TEXT = 500

        /** Fits on one line of a TV card at large font sizes. */
        const val MAX_NICKNAME = 30

        /** Transient failures. A pin mismatch (TLS) or a refusal on the TV needs the user, not a retry. */
        val RETRY = setOf(ConnectionError.CONNECTION_LOST, ConnectionError.TIMEOUT, ConnectionError.UNREACHABLE)
    }
}
