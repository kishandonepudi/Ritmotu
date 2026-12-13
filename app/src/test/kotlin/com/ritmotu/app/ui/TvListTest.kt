package com.ritmotu.app.ui

import com.ritmotu.app.remote.SavedTv
import com.ritmotu.core.data.connection.TvPlatform
import com.ritmotu.core.discovery.DiscoveredTv
import org.junit.Assert.assertEquals
import org.junit.Test

class TvListTest {
    private val bedroom = SavedTv("a1", "Living room", "192.168.1.20", TvPlatform.ANDROID_TV, nickname = "Bedroom")
    private val den = SavedTv("f1", "Den", "192.168.1.30", TvPlatform.FIRE_TV)

    @Test fun `a found TV that is already saved shows once, as saved`() {
        val found = listOf(
            DiscoveredTv("Living room", "192.168.1.20", TvPlatform.ANDROID_TV),
            DiscoveredTv("Living room", "192.168.1.21", TvPlatform.ANDROID_TV)
        )
        val lists = tvLists(listOf(bedroom), found, connectedId = null)
        assertEquals(listOf("Bedroom"), lists.saved.map { it.title })
        assertEquals(listOf("IP address 192.168.1.21"), lists.found.map { it.ip })
    }

    @Test fun `same-named TVs stay apart by address and repeated answers collapse`() {
        val found = listOf(
            DiscoveredTv("TV", "10.0.0.2", TvPlatform.ANDROID_TV),
            DiscoveredTv("TV", "10.0.0.3", TvPlatform.ANDROID_TV),
            DiscoveredTv("TV", "10.0.0.2", TvPlatform.ANDROID_TV)
        )
        val lists = tvLists(emptyList(), found, connectedId = null)
        assertEquals(listOf("IP address 10.0.0.2", "IP address 10.0.0.3"), lists.found.map { it.ip })
        assertEquals(2, lists.found.map { it.key }.toSet().size)
    }

    @Test fun `the same address with another TV type is a different TV`() {
        val found = listOf(DiscoveredTv("Den", "192.168.1.30", TvPlatform.ANDROID_TV))
        assertEquals(1, tvLists(listOf(den), found, connectedId = null).found.size)
    }

    @Test fun `labels say the type and status in words`() {
        val found = listOf(DiscoveredTv("Kitchen", "10.0.0.9", TvPlatform.FIRE_TV))
        val lists = tvLists(listOf(bedroom, den), found, connectedId = "a1")
        val (first, second) = lists.saved
        assertEquals("Android TV / Google TV", first.type)
        assertEquals(TvStatus.CONNECTED, first.status)
        assertEquals("Connected", first.status.text)
        assertEquals("Fire TV", second.type)
        assertEquals(TvStatus.SAVED, second.status)
        assertEquals("Den", second.title)
        val kitchen = lists.found.single()
        assertEquals("New", kitchen.status.text)
        assertEquals(found.single(), kitchen.found)
    }
}
