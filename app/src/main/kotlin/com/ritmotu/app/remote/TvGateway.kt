package com.ritmotu.app.remote

import com.ritmotu.core.data.connection.ConnectionError
import com.ritmotu.core.data.connection.TvConnection
import com.ritmotu.core.data.connection.TvPlatform
import com.ritmotu.core.discovery.DiscoveredTv
import kotlinx.coroutines.flow.Flow

/**
 * A TV the user chose. [id] is our own random UUID (ADR-0004); [toString] leaves out [host].
 * [nickname] is the user's own name for it, if they renamed it on the TV list.
 */
data class SavedTv(
    val id: String,
    val name: String,
    val host: String,
    val platform: TvPlatform,
    val nickname: String? = null
) {
    /** The name to show. */
    val label: String get() = nickname ?: name

    override fun toString(): String = "SavedTv(name=$name, platform=$platform)"
}

/** Saved TVs (F8/F11) and the last one used, for auto-reconnect. App-private prefs, which backups exclude. */
interface SavedTvStore {
    fun all(): List<SavedTv>

    fun last(): SavedTv?

    /** Our device ID for this TV: reused if it is already saved, otherwise new. */
    fun idFor(host: String, platform: TvPlatform): String

    /** Adds or updates [tv] and makes it the last one used. Leaves the nickname alone; see [rename]. */
    fun save(tv: SavedTv)

    /** Sets the user's name for a saved TV; `null` goes back to the name the TV announced. */
    fun rename(id: String, nickname: String?)

    fun remove(id: String)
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

    /** Forgets one TV: removes its pin, so it must pair again (F11). */
    fun forget(tv: SavedTv)

    /** Wipes all app data, keys and certs (F11, D-013). The system closes the app. */

    // Returns false if the system refused to wipe app data.
    fun clearAllData(): Boolean
}
