package com.ritmotu.core.discovery

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.net.wifi.WifiManager
import android.os.Build
import java.net.Inet4Address
import java.net.InetAddress
import kotlin.coroutines.resume
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

/** [ServiceBrowser] on the platform NsdManager. Resolves one service at a time (pre-API 34 limit). */
internal class NsdServiceBrowser(context: Context, private val resolveTimeout: Duration = 2.seconds) : ServiceBrowser {
    private val nsd: NsdManager = context.getSystemService(NsdManager::class.java)

    override fun browse(serviceType: String): Flow<BrowseEvent> = callbackFlow {
        // One ordered queue for found and lost, so a late resolve cannot revive a lost service.
        val pending = Channel<NsdEvent>(Channel.UNLIMITED)
        val listener = object : NsdManager.DiscoveryListener {
            override fun onServiceFound(info: NsdServiceInfo) {
                pending.trySend(NsdEvent.Found(info))
            }

            override fun onServiceLost(info: NsdServiceInfo) {
                pending.trySend(NsdEvent.Lost(info.serviceName))
            }

            override fun onStartDiscoveryFailed(type: String, errorCode: Int) {
                close(DiscoveryException(errorCode))
            }

            override fun onStopDiscoveryFailed(type: String, errorCode: Int) = Unit

            override fun onDiscoveryStarted(type: String) = Unit

            override fun onDiscoveryStopped(type: String) = Unit
        }
        nsd.discoverServices(serviceType, NsdManager.PROTOCOL_DNS_SD, listener)
        launch {
            for (event in pending) {
                when (event) {
                    is NsdEvent.Found -> resolve(event.info)?.let { send(it) }
                    is NsdEvent.Lost -> send(BrowseEvent.Lost(event.serviceName))
                }
            }
        }
        awaitClose {
            pending.close()
            // Throws if discovery never started; nothing else to clean up then.
            runCatching { nsd.stopServiceDiscovery(listener) }
        }
    }

    // Below API 34 only one resolve may run per process; retry briefly when another one is active.
    private suspend fun resolve(info: NsdServiceInfo): BrowseEvent.Found? = withTimeoutOrNull(resolveTimeout) {
        var outcome = resolveOnce(info)
        var retries = 0
        while (outcome == Outcome.Busy && retries < MAX_BUSY_RETRIES) {
            retries++
            delay(BUSY_RETRY_DELAY)
            outcome = resolveOnce(info)
        }
        (outcome as? Outcome.Done)?.found
    }

    @Suppress("DEPRECATION") // resolveService is the only resolve API below 34.
    private suspend fun resolveOnce(info: NsdServiceInfo): Outcome = suspendCancellableCoroutine { cont ->
        val listener = object : NsdManager.ResolveListener {
            override fun onResolveFailed(failed: NsdServiceInfo, errorCode: Int) {
                val busy = errorCode == NsdManager.FAILURE_ALREADY_ACTIVE
                if (cont.isActive) cont.resume(if (busy) Outcome.Busy else Outcome.Done(null))
            }

            override fun onServiceResolved(resolved: NsdServiceInfo) {
                val host = resolved.address()?.hostAddress
                val found = host?.let { BrowseEvent.Found(resolved.serviceName, it) }
                if (cont.isActive) cont.resume(Outcome.Done(found))
            }
        }
        nsd.resolveService(info, listener)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            cont.invokeOnCancellation { runCatching { nsd.stopServiceResolution(listener) } }
        }
    }

    // Prefer IPv4: both TV protocols are reached over IPv4 on home networks.
    private fun NsdServiceInfo.address(): InetAddress? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            hostAddresses.firstOrNull { it is Inet4Address } ?: hostAddresses.firstOrNull()
        } else {
            @Suppress("DEPRECATION")
            host
        }

    private sealed interface NsdEvent {
        class Found(val info: NsdServiceInfo) : NsdEvent

        class Lost(val serviceName: String) : NsdEvent
    }

    private sealed interface Outcome {
        data object Busy : Outcome

        data class Done(val found: BrowseEvent.Found?) : Outcome
    }

    private companion object {
        const val MAX_BUSY_RETRIES = 3
        val BUSY_RETRY_DELAY = 200.milliseconds
    }
}

/** [ScanLock] on a reference-counted Wi-Fi multicast lock. */
internal class WifiScanLock(context: Context) : ScanLock {
    private val lock: WifiManager.MulticastLock = context.getSystemService(WifiManager::class.java)
        .createMulticastLock("ritmotu-discovery")
        .apply { setReferenceCounted(true) }

    override fun acquire() = lock.acquire()

    override fun release() {
        if (lock.isHeld) lock.release()
    }
}
