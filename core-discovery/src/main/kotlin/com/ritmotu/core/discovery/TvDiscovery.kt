package com.ritmotu.core.discovery

import android.content.Context
import com.ritmotu.core.data.connection.TvPlatform
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Finds Android TV / Google TV and Fire TV devices on the LAN with NSD (spec F1, RIT-011).
 *
 * The multicast lock is held only while a scan runs and is always released when it ends.
 */
class TvDiscovery(private val browser: ServiceBrowser, private val lock: ScanLock) {
    /**
     * Scans for at most [timeout] and emits the full device list, deduplicated by host, each time it changes.
     * The flow completes when the timeout ends; cancel it to stop earlier.
     */
    fun scan(timeout: Duration = DEFAULT_SCAN_TIMEOUT): Flow<List<DiscoveredTv>> = channelFlow {
        lock.acquire()
        try {
            val found = LinkedHashMap<String, Entry>()
            withTimeoutOrNull(timeout) {
                merge(
                    platformEvents(SERVICE_ANDROID_TV, TvPlatform.ANDROID_TV),
                    platformEvents(SERVICE_FIRE_TV, TvPlatform.FIRE_TV)
                ).collect { (platform, event) ->
                    if (update(found, platform, event)) send(found.values.map { it.tv })
                }
            }
        } finally {
            lock.release()
        }
    }.distinctUntilChanged()

    // A failing service type must not stop the other one.
    private fun platformEvents(type: String, platform: TvPlatform): Flow<Pair<TvPlatform, BrowseEvent>> =
        browser.browse(type).map { platform to it }.catch { }

    /** Applies [event] to [found]; returns true if the list changed. */
    private fun update(found: MutableMap<String, Entry>, platform: TvPlatform, event: BrowseEvent): Boolean =
        when (event) {
            is BrowseEvent.Found -> {
                val existing = found[event.host]
                // One host may answer both types; the Android TV record wins because it carries the protocol.
                if (existing?.tv?.platform == TvPlatform.ANDROID_TV && platform == TvPlatform.FIRE_TV) {
                    false
                } else {
                    found[event.host] = Entry(event.serviceName, DiscoveredTv(event.serviceName, event.host, platform))
                    true
                }
            }

            is BrowseEvent.Lost ->
                found.values.removeAll { it.serviceName == event.serviceName && it.tv.platform == platform }
        }

    private data class Entry(val serviceName: String, val tv: DiscoveredTv)

    /** Service types and defaults. */
    companion object {
        /** ATV Remote v2 service (Android TV / Google TV). */
        const val SERVICE_ANDROID_TV = "_androidtvremote2._tcp"

        /** Fire TV service, used only to show the device name. */
        const val SERVICE_FIRE_TV = "_amzn-wplay._tcp"

        /** Upper bound of one scan; F1 expects devices within 3 s. */
        val DEFAULT_SCAN_TIMEOUT: Duration = 10.seconds

        /** Builds a [TvDiscovery] backed by the platform NsdManager and Wi-Fi multicast lock. */
        fun create(context: Context): TvDiscovery {
            val app = context.applicationContext
            return TvDiscovery(NsdServiceBrowser(app), WifiScanLock(app))
        }
    }
}
