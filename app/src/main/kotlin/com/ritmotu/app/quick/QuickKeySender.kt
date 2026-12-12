package com.ritmotu.app.quick

import com.ritmotu.app.remote.ActiveSession
import com.ritmotu.app.remote.SavedTv
import com.ritmotu.app.remote.SavedTvStore
import com.ritmotu.app.remote.TvGateway
import com.ritmotu.core.data.connection.ConnectionError
import com.ritmotu.core.data.connection.ConnectionState
import com.ritmotu.core.data.connection.RemoteKey
import com.ritmotu.core.data.connection.TvConnection
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/** What happened to one widget or tile press. Holds no TV address, so it is safe to log. */
enum class QuickResult { SENT, NO_TV, NEEDS_PAIRING, FAILED }

/**
 * Sends single keys to the last-used TV for the widget and the tile (F9), without opening the app.
 *
 * If the remote screen is connected to that TV, the key goes through its [ActiveSession]. Otherwise this opens its
 * own short-lived [TvConnection], closed [lingerMs] after the last press. Nothing runs in the background after.
 */
@Singleton
class QuickKeySender internal constructor(
    private val gateway: TvGateway,
    private val store: SavedTvStore,
    private val session: ActiveSession,
    private val scope: CoroutineScope,
    private val lingerMs: Long
) {
    @Inject
    constructor(gateway: TvGateway, store: SavedTvStore, session: ActiveSession) :
        this(gateway, store, session, CoroutineScope(SupervisorJob() + Dispatchers.IO), LINGER_MS)

    private val lock = Mutex()
    private var tvId: String? = null
    private var open: TvConnection? = null
    private var closer: Job? = null

    /** Presses [key] off the caller's thread and reports the result to [done]. Finishes within [PRESS_TIMEOUT_MS]. */
    fun press(key: RemoteKey, done: (QuickResult) -> Unit): Job = scope.launch {
        var result = QuickResult.FAILED
        try {
            result = send(key)
        } finally {
            done(result)
        }
    }

    /** Presses [key] on the last-used TV within [PRESS_TIMEOUT_MS], queue time included. Never throws. */
    suspend fun send(key: RemoteKey): QuickResult =
        withTimeoutOrNull(PRESS_TIMEOUT_MS) { lock.withLock { sendLocked(key) } } ?: QuickResult.FAILED

    // A widget or tile press must never crash the process, whatever the protocol or Keystore throws.
    @Suppress("TooGenericExceptionCaught")
    private suspend fun sendLocked(key: RemoteKey): QuickResult {
        closer?.cancel()
        var result = QuickResult.FAILED
        try {
            result = pressLocked(key)
        } catch (e: CancellationException) {
            throw e
        } catch (expected: Exception) {
            result = QuickResult.FAILED
        } finally {
            if (result == QuickResult.SENT && open != null) scheduleClose() else closeLocked()
        }
        return result
    }

    private suspend fun pressLocked(key: RemoteKey): QuickResult {
        val tv = store.last() ?: return QuickResult.NO_TV
        val shared = session.connectionFor(tv.id)
        shared?.send(key)
        return if (shared != null) QuickResult.SENT else pressOwn(tv, key)
    }

    private suspend fun pressOwn(tv: SavedTv, key: RemoteKey): QuickResult {
        val connection = connectionFor(tv)
        if (connection.state.value != ConnectionState.Connected) connection.connect()
        return when (val state = connection.state.value) {
            ConnectionState.Connected -> {
                connection.send(key)
                QuickResult.SENT
            }

            ConnectionState.PairingRequired -> QuickResult.NEEDS_PAIRING

            // Fire TV: "Allow debugging" not accepted yet.
            is ConnectionState.Error ->
                if (state.reason == ConnectionError.ACCESS_DENIED) QuickResult.NEEDS_PAIRING else QuickResult.FAILED

            else -> QuickResult.FAILED
        }
    }

    private fun scheduleClose() {
        closer = scope.launch {
            delay(lingerMs)
            lock.withLock { closeLocked() }
        }
    }

    private suspend fun connectionFor(tv: SavedTv): TvConnection {
        val current = open
        if (current != null && tvId == tv.id) return current
        closeLocked()
        return gateway.connection(tv).also {
            open = it
            tvId = tv.id
        }
    }

    private suspend fun closeLocked() {
        val connection = open ?: return
        open = null
        tvId = null
        withContext(NonCancellable) { runCatching { connection.disconnect() } }
    }

    internal companion object {
        /** Keeps quick presses (Vol+ Vol+ Vol+) on one session, then lets it go. */
        const val LINGER_MS = 5_000L

        /** Below the ~10 s a broadcast receiver may run with `goAsync()`. */
        const val PRESS_TIMEOUT_MS = 8_000L
    }
}
