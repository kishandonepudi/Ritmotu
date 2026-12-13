package com.ritmotu.app.ui

import com.ritmotu.app.remote.SavedTv
import com.ritmotu.core.data.connection.TvPlatform
import com.ritmotu.core.discovery.DiscoveredTv

/** Where a TV on the list stands, always shown in words as well as by the card border. */
enum class TvStatus(val text: String) {
    CONNECTED("Connected"),
    SAVED("Saved"),
    NEW("New")
}

/**
 * One card on the TV list. Exactly one of [saved] or [found] says what tapping it connects to.
 * [key] stays the same across scans so the list doesn't redraw cards that didn't change.
 */
data class TvEntry(
    val key: String,
    val title: String,
    val type: String,
    val ip: String,
    val status: TvStatus,
    val saved: SavedTv? = null,
    val found: DiscoveredTv? = null
)

/** The two sections of the home screen. */
data class TvLists(val saved: List<TvEntry>, val found: List<TvEntry>)

/**
 * Builds the home screen lists. A found TV that is already saved shows once, under the saved TVs, and
 * repeated mDNS answers for one TV collapse. Matching is by address and type, not by name, because
 * two TVs in one home often share a name; the IP line is what tells those apart.
 */
fun tvLists(saved: List<SavedTv>, found: List<DiscoveredTv>, connectedId: String?): TvLists {
    val savedKeys = saved.map { it.host to it.platform }.toSet()
    val savedEntries = saved.map { tv ->
        TvEntry(
            key = "saved/${tv.id}",
            title = tv.label,
            type = platformLabel(tv.platform),
            ip = ipLine(tv.host),
            status = if (tv.id == connectedId) TvStatus.CONNECTED else TvStatus.SAVED,
            saved = tv
        )
    }
    val foundEntries = found
        .distinctBy { it.host to it.platform }
        .filterNot { (it.host to it.platform) in savedKeys }
        .map { tv ->
            TvEntry(
                key = "found/${tv.platform}/${tv.host}",
                title = tv.name,
                type = platformLabel(tv.platform),
                ip = ipLine(tv.host),
                status = TvStatus.NEW,
                found = tv
            )
        }
    return TvLists(savedEntries, foundEntries)
}

fun platformLabel(platform: TvPlatform) = when (platform) {
    TvPlatform.ANDROID_TV -> "Android TV / Google TV"
    TvPlatform.FIRE_TV -> "Fire TV"
}

private fun ipLine(host: String) = "IP address $host"
