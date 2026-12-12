package com.ritmotu.app.quick

import com.ritmotu.app.remote.SavedTv
import com.ritmotu.app.remote.SavedTvStore
import com.ritmotu.app.remote.TvGateway
import com.ritmotu.core.data.connection.ConnectionState
import com.ritmotu.core.data.connection.RemoteKey
import com.ritmotu.core.data.connection.TvConnection
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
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
 * It owns its own short-lived [TvConnection], separate from the remote screen's session. Each press connects if
 * needed and sends; the connection is closed [lingerMs] after the last press. Nothing runs in the background after.
 */
@Singleton
class QuickKeySender internal constructor(
    private val gateway: TvGateway,
    private val store: SavedTvStore,
    private val scope: CoroutineScope,
    private val lingerMs: Long
) {
    @Inject
    constructor(gateway: TvGateway, store: SavedTvStore) :
        this(gateway, store, CoroutineScope(SupervisorJob() + Dispatchers.IO), LINGER_MS)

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

    /** Presses [key] on the last-used TV. Never throws for a TV that is off, gone or unpaired. */
    suspend fun send(key: RemoteKey): QuickResult = lock.withLock {
        val tv = store.last() ?: return@withLock QuickResult.NO_TV
        closer?.cancel()
        val result = withTimeoutOrNull(PRESS_TIMEOUT_MS) { pressOn(tv, key) } ?: QuickResult.FAILED
        if (result == QuickResult.SENT) {
            closer = scope.launch {
                delay(lingerMs)
                lock.withLock { closeLocked() }
            }
        } else {
            closeLocked()
        }
        result
    }

    private suspend fun pressOn(tv: SavedTv, key: RemoteKey): QuickResult = try {
        val connection = connectionFor(tv)
        if (connection.state.value != ConnectionState.Connected) connection.connect()
        when (connection.state.value) {
            ConnectionState.Connected -> {
                connection.send(key)
                QuickResult.SENT
            }

            ConnectionState.PairingRequired -> QuickResult.NEEDS_PAIRING

            else -> QuickResult.FAILED
        }
    } catch (expected: IOException) {
        QuickResult.FAILED
    } catch (expected: IllegalStateException) {
        QuickResult.FAILED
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
