package com.ritmotu.app.remote

import com.ritmotu.core.data.connection.ConnectionState
import com.ritmotu.core.data.connection.TvConnection
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The remote screen's open session, shared read-only with the widget and tile (F9) so they reuse it instead of
 * opening a second connection to the same TV. [RemoteViewModel] is the only writer.
 */
@Singleton
class ActiveSession @Inject constructor() {
    private class Entry(val tvId: String, val connection: TvConnection)

    private val current = AtomicReference<Entry?>(null)

    fun publish(tvId: String, connection: TvConnection) = current.set(Entry(tvId, connection))

    /** Clears the session only if it is still [connection], so a late clear cannot drop a newer one. */
    fun clear(connection: TvConnection) {
        current.updateAndGet { e -> e?.takeIf { it.connection !== connection } }
    }

    /** The shared connection to [tvId], or `null` if the remote screen is not connected to that TV right now. */
    fun connectionFor(tvId: String): TvConnection? = current.get()
        ?.takeIf { it.tvId == tvId && it.connection.state.value == ConnectionState.Connected }
        ?.connection
}
