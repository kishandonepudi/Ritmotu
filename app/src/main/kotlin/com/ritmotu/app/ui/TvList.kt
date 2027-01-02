package com.ritmotu.app.ui

import com.ritmotu.app.remote.SavedTv
import com.ritmotu.core.data.connection.TvPlatform
import com.ritmotu.core.discovery.DiscoveredTv

/** Where a TV on the list stands, always shown in words as well as by the card border. */
enum class TvStatus(val text: String) {
    CONNECTED("Connected"),
    AVAILABLE("Available"),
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

/** One unified list of TV entries, sorted by relevance. */
data class TvLists(val entries: List<TvEntry>)

/**
 * Builds a unified list of TV entries sorted by relevance:
 * 1. Connected (currently active)
 * 2. Available (saved + found on current Wi-Fi)
 * 3. New (previously unseen)
 *
 * Matching is by address and type, not by name, because two TVs in one home
 * often share a name; the IP line is what tells those apart.
 */
fun tvLists(saved: List<SavedTv>, found: List<DiscoveredTv>, connectedId: String?): TvLists {
    val savedKeys = saved.map { it.host to it.platform }.toSet()

    // --- Build entries from saved TVs ---
    val savedEntries = saved.map { tv ->
        val isConnected = tv.id == connectedId
        val isAvailable = found.any { it.host to it.platform == (tv.host to tv.platform) }
        val status = when {
            isConnected -> TvStatus.CONNECTED
            isAvailable -> TvStatus.AVAILABLE  // saved but also found on Wi-Fi
            else -> TvStatus.SAVED  // saved but not currently on Wi-Fi
        }
        TvEntry(
            key = "saved/${tv.id}",
            title = tv.label,
            type = platformLabel(tv.platform),
            ip = ipLine(tv.host),
            status = status,
            saved = tv
        )
    }

    // --- Build entries from found TVs (new discoveries) ---
    val foundNewEntries = found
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

    // --- Combine and sort ---
    // Sort order: CONNECTED > AVAILABLE > SAVED > NEW
    val allEntries = savedEntries + foundNewEntries
    val sortedEntries = allEntries.sortedBy { entry ->
        when (entry.status) {
            TvStatus.CONNECTED -> 0
            TvStatus.AVAILABLE -> 1
            TvStatus.SAVED -> 2
            TvStatus.NEW -> 3
                    }
    }

    return TvLists(sortedEntries)
}

fun platformLabel(platform: TvPlatform) = when (platform) {
    TvPlatform.ANDROID_TV -> "Android TV / Google TV"
    TvPlatform.FIRE_TV -> "Fire TV"
}

private fun ipLine(host: String) = "IP address $host"
