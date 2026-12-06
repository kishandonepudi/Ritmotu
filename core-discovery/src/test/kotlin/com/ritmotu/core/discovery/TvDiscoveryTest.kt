package com.ritmotu.core.discovery

import com.ritmotu.core.data.connection.TvPlatform
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class TvDiscoveryTest {
    /** Fake NsdManager: replays scripted events per service type, then keeps browsing until cancelled. */
    private class FakeBrowser(
        private val events: Map<String, List<BrowseEvent>>,
        private val failing: Set<String> = emptySet(),
        private val startDelay: Map<String, Duration> = emptyMap()
    ) : ServiceBrowser {
        override fun browse(serviceType: String): Flow<BrowseEvent> = flow {
            if (serviceType in failing) throw DiscoveryException(errorCode = 0)
            startDelay[serviceType]?.let { delay(it) }
            events[serviceType].orEmpty().forEach { emit(it) }
            awaitCancellation()
        }
    }

    private class FakeLock : ScanLock {
        var acquired = 0
        var released = 0

        override fun acquire() {
            acquired++
        }

        override fun release() {
            released++
        }
    }

    private val atv = TvDiscovery.SERVICE_ANDROID_TV
    private val fire = TvDiscovery.SERVICE_FIRE_TV

    @Test
    fun `lists both platforms`() = runTest {
        val browser = FakeBrowser(
            mapOf(
                atv to listOf(BrowseEvent.Found("Living room", "10.0.0.2")),
                fire to listOf(BrowseEvent.Found("Bedroom", "10.0.0.3"))
            )
        )
        val last = TvDiscovery(browser, FakeLock()).scan(1.seconds).toList().last()
        assertEquals(
            setOf(
                DiscoveredTv("Living room", "10.0.0.2", TvPlatform.ANDROID_TV),
                DiscoveredTv("Bedroom", "10.0.0.3", TvPlatform.FIRE_TV)
            ),
            last.toSet()
        )
    }

    @Test
    fun `deduplicates by host and prefers the Android TV record`() = runTest {
        val browser = FakeBrowser(
            mapOf(
                atv to listOf(BrowseEvent.Found("TV", "10.0.0.2"), BrowseEvent.Found("TV again", "10.0.0.2")),
                fire to listOf(BrowseEvent.Found("Fire name", "10.0.0.2"))
            )
        )
        val last = TvDiscovery(browser, FakeLock()).scan(1.seconds).toList().last()
        assertEquals(1, last.size)
        assertEquals(TvPlatform.ANDROID_TV, last.single().platform)
    }

    @Test
    fun `lost service is removed`() = runTest {
        val browser = FakeBrowser(
            mapOf(atv to listOf(BrowseEvent.Found("TV", "10.0.0.2"), BrowseEvent.Lost("TV")))
        )
        val last = TvDiscovery(browser, FakeLock()).scan(1.seconds).toList().last()
        assertEquals(emptyList<DiscoveredTv>(), last)
    }

    @Test
    fun `failing service type does not stop the other`() = runTest {
        val browser = FakeBrowser(mapOf(fire to listOf(BrowseEvent.Found("Fire", "10.0.0.3"))), failing = setOf(atv))
        val last = TvDiscovery(browser, FakeLock()).scan(1.seconds).toList().last()
        assertEquals(listOf(DiscoveredTv("Fire", "10.0.0.3", TvPlatform.FIRE_TV)), last)
    }

    @Test
    fun `lock is released after the timeout`() = runTest {
        val lock = FakeLock()
        TvDiscovery(FakeBrowser(emptyMap()), lock).scan(1.seconds).toList()
        assertEquals(1, lock.acquired)
        assertEquals(1, lock.released)
    }

    @Test
    fun `lock is released when the collector cancels`() = runTest {
        val lock = FakeLock()
        val browser = FakeBrowser(mapOf(atv to listOf(BrowseEvent.Found("TV", "10.0.0.2"))))
        TvDiscovery(browser, lock).scan(10.seconds).first()
        assertEquals(1, lock.released)
    }

    @Test
    fun `Fire found first then Android TV on the same host - Android TV wins`() = runTest {
        val browser = FakeBrowser(
            mapOf(
                fire to listOf(BrowseEvent.Found("Fire name", "10.0.0.2")),
                atv to listOf(BrowseEvent.Found("TV", "10.0.0.2"))
            ),
            startDelay = mapOf(atv to 100.milliseconds)
        )
        val lists = TvDiscovery(browser, FakeLock()).scan(1.seconds).toList()
        assertEquals(listOf(DiscoveredTv("Fire name", "10.0.0.2", TvPlatform.FIRE_TV)), lists.first())
        assertEquals(listOf(DiscoveredTv("TV", "10.0.0.2", TvPlatform.ANDROID_TV)), lists.last())
    }

    @Test
    fun `Fire lost does not remove the Android TV entry on a shared host`() = runTest {
        val browser = FakeBrowser(
            mapOf(
                atv to listOf(BrowseEvent.Found("TV", "10.0.0.2")),
                fire to listOf(BrowseEvent.Found("Fire name", "10.0.0.2"), BrowseEvent.Lost("Fire name"))
            ),
            startDelay = mapOf(fire to 100.milliseconds)
        )
        val last = TvDiscovery(browser, FakeLock()).scan(1.seconds).toList().last()
        assertEquals(listOf(DiscoveredTv("TV", "10.0.0.2", TvPlatform.ANDROID_TV)), last)
    }

    @Test
    fun `toString never contains the host`() {
        val tv = DiscoveredTv("TV", "10.0.0.2", TvPlatform.ANDROID_TV)
        assertFalse(tv.toString().contains("10.0.0.2"))
        assertFalse(BrowseEvent.Found("TV", "10.0.0.2").toString().contains("10.0.0.2"))
    }
}
