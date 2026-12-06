package com.ritmotu.core.discovery

import kotlinx.coroutines.flow.Flow

/** DNS-SD browsing, kept behind an interface so [TvDiscovery] can be tested on the JVM with a fake. */
interface ServiceBrowser {
    /** Browses [serviceType] until the collector cancels. May fail with [DiscoveryException]. */
    fun browse(serviceType: String): Flow<BrowseEvent>
}

/** One result of [ServiceBrowser.browse]. */
sealed interface BrowseEvent {
    /** The DNS-SD instance [serviceName] was resolved to [host]. */
    data class Found(val serviceName: String, val host: String) : BrowseEvent {
        override fun toString(): String = "Found(serviceName=$serviceName)"
    }

    /** The DNS-SD instance [serviceName] left the network. */
    data class Lost(val serviceName: String) : BrowseEvent
}

/** A multicast lock. [acquire] and [release] are always called in pairs by [TvDiscovery]. */
interface ScanLock {
    /** Lets the Wi-Fi stack deliver multicast packets to the app. */
    fun acquire()

    /** Stops multicast delivery for this holder. */
    fun release()
}

/** Browsing could not start; [errorCode] is the platform's NSD failure code. */
class DiscoveryException(val errorCode: Int) : Exception("NSD discovery failed: $errorCode")
