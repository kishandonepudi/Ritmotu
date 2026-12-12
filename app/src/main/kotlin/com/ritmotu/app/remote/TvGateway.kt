package com.ritmotu.app.remote

import com.ritmotu.core.data.connection.ConnectionError
import com.ritmotu.core.data.connection.TvConnection
import com.ritmotu.core.data.connection.TvPlatform
import com.ritmotu.core.discovery.DiscoveredTv
import kotlinx.coroutines.flow.Flow

/** A TV the user chose. [id] is our own random UUID (ADR-0004); [toString] leaves out [host]. */
data class SavedTv(val id: String, val name: String, val host: String, val platform: TvPlatform) {
    override fun toString(): String = "SavedTv(name=$name, platform=$platform)"
}

/** Remembers the last TV for auto-reconnect (F8). Kept in app-private prefs, which backups exclude. */
interface SavedTvStore {
    fun last(): SavedTv?

    /** Our device ID for this TV: reused if it is the saved one, otherwise new. */
    fun idFor(host: String, platform: TvPlatform): String

    fun save(tv: SavedTv)
}

/** Everything the remote screen needs from the protocol modules, behind one seam for tests. */
interface TvGateway {
    fun scan(): Flow<List<DiscoveredTv>>

    /** True while a local network (Wi-Fi or Ethernet) is up. Reconnects pause while it is false (ADR-0004). */
    fun lanAvailable(): Flow<Boolean>

    fun connection(tv: SavedTv): TvConnection

    /** Asks the TV to show a pairing code. Returns `null` on success. */
    suspend fun startPairing(host: String): ConnectionError?

    /** Sends the code the user typed. Returns `null` once paired. */
    suspend fun submitCode(deviceId: String, code: String): ConnectionError?

    fun cancelPairing()
}
