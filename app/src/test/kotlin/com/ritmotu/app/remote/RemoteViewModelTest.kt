package com.ritmotu.app.remote

import com.ritmotu.app.ui.statusText
import com.ritmotu.core.data.connection.ConnectionError
import com.ritmotu.core.data.connection.ConnectionState
import com.ritmotu.core.data.connection.RemoteKey
import com.ritmotu.core.data.connection.TvConnection
import com.ritmotu.core.data.connection.TvPlatform
import com.ritmotu.core.discovery.DiscoveredTv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RemoteViewModelTest {
    private class FakeConnection(private val outcome: () -> ConnectionState) : TvConnection {
        var connects = 0
        val sent = mutableListOf<RemoteKey>()
        override val state = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)

        override suspend fun connect() {
            connects++
            state.value = outcome()
        }

        override suspend fun send(key: RemoteKey) {
            if (state.value == ConnectionState.Connected) sent += key
        }

        val typed = mutableListOf<String>()

        override suspend fun sendText(s: String) {
            if (state.value == ConnectionState.Connected) typed += s
        }

        override suspend fun disconnect() {
            state.value = ConnectionState.Disconnected
        }
    }

    private class FakeGateway : TvGateway {
        var paired = false
        var failWith: ConnectionError? = null
        val lan = MutableStateFlow(true)
        val connections = mutableListOf<FakeConnection>()
        var found = listOf(DiscoveredTv("Living room", "192.168.1.20", TvPlatform.ANDROID_TV))

        override fun scan(): Flow<List<DiscoveredTv>> = flowOf(found)

        override fun lanAvailable(): Flow<Boolean> = lan

        override fun connection(tv: SavedTv): TvConnection = FakeConnection { outcome() }.also { connections += it }

        private fun outcome(): ConnectionState = failWith?.let { ConnectionState.Error(it) }
            ?: if (paired) ConnectionState.Connected else ConnectionState.PairingRequired

        override suspend fun startPairing(host: String): ConnectionError? = null

        override suspend fun submitCode(deviceId: String, code: String): ConnectionError? =
            if (code == "ABC123") null.also { paired = true } else ConnectionError.PAIRING_REJECTED

        override fun cancelPairing() = Unit

        val forgotten = mutableListOf<String>()
        var cleared = false

        override fun forget(tv: SavedTv) {
            forgotten += tv.id
        }

        override fun clearAllData(): Boolean {
            cleared = true
            return true
        }
    }

    /** [saved] is the last TV used; [others] are the rest of the list. */
    private class FakeStore(var saved: SavedTv? = null) : SavedTvStore {
        val others = mutableListOf<SavedTv>()

        override fun all() = (listOfNotNull(saved) + others).distinctBy { it.id }

        override fun last() = saved

        override fun idFor(host: String, platform: TvPlatform) = "id-$host"

        override fun save(tv: SavedTv) {
            saved?.let { if (it.id != tv.id) others += it }
            others.removeAll { it.id == tv.id }
            saved = tv
        }

        override fun rename(id: String, nickname: String?) {
            saved = saved?.let { if (it.id == id) it.copy(nickname = nickname) else it }
            others.replaceAll { if (it.id == id) it.copy(nickname = nickname) else it }
        }

        override fun remove(id: String) {
            others.removeAll { it.id == id }
            if (saved?.id == id) saved = null
        }
    }

    private val gateway = FakeGateway()
    private val store = FakeStore()

    private val main = UnconfinedTestDispatcher()

    private fun vm() = RemoteViewModel(gateway, store, Backoff { 1.0 }, ActiveSession())

    private fun advance(ms: Long) {
        main.scheduler.advanceTimeBy(ms)
        main.scheduler.runCurrent()
    }

    @Before fun setUp() = Dispatchers.setMain(main)

    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun `starts disconnected with no saved TV`() {
        val vm = vm()
        assertEquals(ConnectionState.Disconnected, vm.ui.value.connection)
        assertTrue(gateway.connections.isEmpty())
    }

    @Test fun `picker lists found TVs and choosing one asks for pairing`() {
        val vm = vm()
        vm.openPicker()
        assertEquals(gateway.found, vm.ui.value.found)
        vm.choose(gateway.found.first())
        assertFalse(vm.ui.value.pickerOpen)
        assertEquals("Living room", store.saved?.name)
        assertEquals(ConnectionState.PairingRequired, vm.ui.value.connection)
        assertEquals(PairingUi(awaitingCode = true), vm.ui.value.pairing)
    }

    @Test fun `wrong code keeps the dialog, right code connects and keys are sent`() {
        val vm = vm()
        vm.choose(gateway.found.first())
        vm.submitCode("000000")
        assertEquals(PairingUi(true, ConnectionError.PAIRING_REJECTED), vm.ui.value.pairing)
        vm.submitCode(" abc123 ")
        assertNull(vm.ui.value.pairing)
        assertEquals(ConnectionState.Connected, vm.ui.value.connection)
        vm.press(RemoteKey.HOME)
        assertEquals(listOf(RemoteKey.HOME), gateway.connections.last().sent)
    }

    @Test fun `saved TV reconnects on launch`() {
        gateway.paired = true
        store.saved = SavedTv("id", "Bedroom", "10.0.0.5", TvPlatform.ANDROID_TV)
        val vm = vm()
        assertEquals(ConnectionState.Connected, vm.ui.value.connection)
        assertEquals("Bedroom", vm.ui.value.tvName)
    }

    @Test fun `switching TVs quickly closes every earlier connection`() {
        gateway.paired = true
        val vm = vm()
        vm.chooseManual("10.0.0.1", TvPlatform.ANDROID_TV)
        vm.chooseManual("10.0.0.2", TvPlatform.ANDROID_TV)
        vm.chooseManual("10.0.0.3", TvPlatform.ANDROID_TV)
        val (a, b, c) = gateway.connections
        assertEquals(ConnectionState.Disconnected, a.state.value)
        assertEquals(ConnectionState.Disconnected, b.state.value)
        assertEquals(ConnectionState.Connected, c.state.value)
        vm.press(RemoteKey.UP)
        vm.press(RemoteKey.OK)
        assertEquals(listOf(RemoteKey.UP, RemoteKey.OK), c.sent)
    }

    @Test fun `manual entry rejects a bad address`() {
        val vm = vm()
        assertFalse(vm.chooseManual("not-an-ip", TvPlatform.FIRE_TV))
        assertFalse(vm.chooseManual("300.1.1.1", TvPlatform.FIRE_TV))
        assertTrue(vm.chooseManual(" 192.168.1.9 ", TvPlatform.FIRE_TV))
        vm.confirmFireSetup()
        assertEquals("192.168.1.9", store.saved?.host)
    }

    @Test fun `Fire TV shows setup steps first and connects only after Connect`() {
        gateway.paired = true
        val vm = vm()
        vm.chooseManual("10.0.0.7", TvPlatform.FIRE_TV)
        assertEquals("10.0.0.7", vm.ui.value.fireSetup)
        assertTrue(gateway.connections.isEmpty())
        assertNull(store.saved)
        vm.confirmFireSetup()
        assertNull(vm.ui.value.fireSetup)
        assertEquals(TvPlatform.FIRE_TV, vm.ui.value.platform)
        assertEquals(ConnectionState.Connected, vm.ui.value.connection)
        assertEquals(TvPlatform.FIRE_TV, store.saved?.platform)
    }

    @Test fun `cancelling Fire TV setup connects nothing`() {
        val vm = vm()
        vm.chooseManual("10.0.0.7", TvPlatform.FIRE_TV)
        vm.cancelFireSetup()
        vm.confirmFireSetup()
        assertNull(vm.ui.value.fireSetup)
        assertTrue(gateway.connections.isEmpty())
        assertNull(store.saved)
    }

    @Test fun `Fire TV status tells the user what to do on the TV`() {
        val denied = ConnectionState.Error(ConnectionError.ACCESS_DENIED)
        val off = ConnectionState.Error(ConnectionError.NOT_SUPPORTED)
        assertTrue(statusText("Den", ConnectionState.Connecting, TvPlatform.FIRE_TV).contains("Allow debugging"))
        assertTrue(statusText("Den", denied, TvPlatform.FIRE_TV).contains("choose Allow"))
        assertTrue(statusText("Den", off, TvPlatform.FIRE_TV).contains("Developer options"))
        assertEquals("● Connecting to Den…", statusText("Den", ConnectionState.Connecting, TvPlatform.ANDROID_TV))
    }

    @Test fun `unsupported TV status names it and the supported devices in plain text`() {
        val unsupported = ConnectionState.Error(ConnectionError.NOT_SUPPORTED)
        assertEquals(
            "● Den isn't supported. Ritmotu works with Android TV, Google TV and Fire OS Fire TV devices.",
            statusText("Den", unsupported, TvPlatform.ANDROID_TV)
        )
        assertTrue(statusText(null, unsupported).startsWith("● This TV isn't supported."))
        assertTrue(statusText("Den", unsupported, TvPlatform.FIRE_TV).contains("Vega OS aren't supported"))
        val tls = statusText("Den", ConnectionState.Error(ConnectionError.TLS_FAILURE), TvPlatform.ANDROID_TV)
        assertTrue(tls.startsWith("● Couldn't set up a secure connection to Den."))
    }

    @Test fun `a dropped session reconnects after the backoff and drops keys meanwhile`() {
        gateway.paired = true
        store.saved = SavedTv("id", "Den", "10.0.0.5", TvPlatform.ANDROID_TV)
        val vm = vm()
        val c = gateway.connections.single()
        c.state.value = ConnectionState.Error(ConnectionError.CONNECTION_LOST)
        assertTrue(vm.ui.value.reconnecting)
        vm.press(RemoteKey.OK)
        advance(499)
        assertEquals(1, c.connects)
        advance(1)
        assertEquals(2, c.connects)
        assertFalse(vm.ui.value.reconnecting)
        assertEquals(ConnectionState.Connected, vm.ui.value.connection)
        assertTrue(c.sent.isEmpty())
    }

    @Test fun `a TV that never connected is not retried until the user retries`() {
        gateway.failWith = ConnectionError.UNREACHABLE
        store.saved = SavedTv("id", "Den", "10.0.0.5", TvPlatform.ANDROID_TV)
        val vm = vm()
        val c = gateway.connections.single()
        advance(60_000)
        assertEquals(1, c.connects)
        assertFalse(vm.ui.value.reconnecting)
        assertEquals(ConnectionState.Error(ConnectionError.UNREACHABLE), vm.ui.value.connection)
        vm.reconnect()
        advance(60_000)
        assertEquals(1, gateway.connections.last().connects)
        assertEquals(2, gateway.connections.size)
    }

    @Test fun `a connection lost before Connected is still retried`() {
        gateway.failWith = ConnectionError.CONNECTION_LOST
        store.saved = SavedTv("id", "Den", "10.0.0.5", TvPlatform.ANDROID_TV)
        vm()
        val c = gateway.connections.single()
        advance(500)
        assertEquals(2, c.connects)
    }

    @Test fun `an unreachable TV is retried with growing delays after it had connected`() {
        gateway.paired = true
        store.saved = SavedTv("id", "Den", "10.0.0.5", TvPlatform.ANDROID_TV)
        val vm = vm()
        val c = gateway.connections.single()
        gateway.failWith = ConnectionError.UNREACHABLE
        c.state.value = ConnectionState.Error(ConnectionError.CONNECTION_LOST)
        advance(500)
        assertEquals(2, c.connects)
        advance(999)
        assertEquals(2, c.connects)
        advance(1)
        assertEquals(3, c.connects)
        advance(2_000)
        assertEquals(4, c.connects)
        assertTrue(vm.ui.value.reconnecting)
    }

    @Test fun `refusals, pin mismatches and unsupported TVs are never retried`() {
        for (error in listOf(
            ConnectionError.ACCESS_DENIED,
            ConnectionError.TLS_FAILURE,
            ConnectionError.NOT_SUPPORTED
        )) {
            gateway.failWith = error
            gateway.connections.clear()
            store.saved = SavedTv("id", "Den", "10.0.0.5", TvPlatform.ANDROID_TV)
            val vm = vm()
            advance(60_000)
            assertEquals(1, gateway.connections.single().connects)
            assertFalse(vm.ui.value.reconnecting)
        }
    }

    @Test fun `retries pause without a LAN or a visible screen and resume at once`() {
        gateway.paired = true
        store.saved = SavedTv("id", "Den", "10.0.0.5", TvPlatform.ANDROID_TV)
        val vm = vm()
        val c = gateway.connections.single()
        gateway.failWith = ConnectionError.UNREACHABLE
        c.state.value = ConnectionState.Error(ConnectionError.CONNECTION_LOST)
        gateway.lan.value = false
        advance(60_000)
        assertEquals(1, c.connects)
        gateway.lan.value = true
        assertEquals(2, c.connects)
        vm.setForeground(false)
        advance(60_000)
        assertEquals(2, c.connects)
        vm.setForeground(true)
        assertEquals(3, c.connects)
    }

    @Test fun `backoff doubles to a 30 s cap, applies jitter and resets`() {
        val plain = Backoff { 1.0 }
        val delays = List(8) { plain.next() }
        assertEquals(listOf(500L, 1_000, 2_000, 4_000, 8_000, 16_000, 30_000, 30_000), delays)
        plain.reset()
        assertEquals(500L, plain.next())
        assertEquals(400L, Backoff { 0.8 }.next())
        assertEquals(600L, Backoff { 1.2 }.next())
        val high = Backoff { 1.2 }
        assertEquals(30_000L, List(8) { high.next() }.last())
    }

    @Test fun `typed text reaches the TV in order with keys, cleaned and capped`() {
        gateway.paired = true
        store.saved = SavedTv("id", "Den", "10.0.0.5", TvPlatform.ANDROID_TV)
        val vm = vm()
        val c = gateway.connections.single()
        vm.type("  ")
        vm.type("news\n\ttoday")
        vm.press(RemoteKey.OK)
        vm.type("x".repeat(600))
        vm.type("y".repeat(499) + "\uD83D\uDE00")
        assertEquals(listOf("newstoday", "x".repeat(500), "y".repeat(499)), c.typed)
        assertEquals(listOf(RemoteKey.OK), c.sent)
    }

    @Test fun `text typed while disconnected is dropped`() {
        gateway.failWith = ConnectionError.ACCESS_DENIED
        store.saved = SavedTv("id", "Den", "10.0.0.5", TvPlatform.FIRE_TV)
        val vm = vm()
        vm.type("hello")
        assertTrue(gateway.connections.single().typed.isEmpty())
    }

    @Test fun `picker lists saved TVs and a saved Fire TV connects without the setup steps`() {
        gateway.paired = true
        val fire = SavedTv("f1", "Den", "10.0.0.8", TvPlatform.FIRE_TV)
        store.others += fire
        val vm = vm()
        vm.openPicker()
        assertEquals(listOf(fire), vm.ui.value.saved)
        vm.chooseSaved(fire)
        assertNull(vm.ui.value.fireSetup)
        assertEquals(ConnectionState.Connected, vm.ui.value.connection)
        assertEquals(fire, store.last())
    }

    @Test fun `forgetting the current TV disconnects it and removes its pin`() {
        gateway.paired = true
        val tv = SavedTv("a1", "Bedroom", "10.0.0.5", TvPlatform.ANDROID_TV)
        store.saved = tv
        val vm = vm()
        val c = gateway.connections.single()
        vm.forget(tv)
        assertEquals(ConnectionState.Disconnected, c.state.value)
        assertEquals(ConnectionState.Disconnected, vm.ui.value.connection)
        assertNull(vm.ui.value.tvName)
        assertEquals(listOf("a1"), gateway.forgotten)
        assertTrue(store.all().isEmpty())
        vm.reconnect()
        assertEquals(1, gateway.connections.size)
    }

    @Test fun `clear all data hands off to the system wipe`() {
        val vm = vm()
        vm.clearAllData()
        assertTrue(gateway.cleared)
    }

    @Test fun `renaming the current TV shows the new name and survives a reconnect`() {
        gateway.paired = true
        val tv = SavedTv("a1", "Bedroom", "10.0.0.5", TvPlatform.ANDROID_TV)
        store.saved = tv
        val vm = vm()
        vm.rename(tv, "  Kids room\n ")
        assertEquals("Kids room", vm.ui.value.tvName)
        assertEquals("Kids room", store.all().single().nickname)
        vm.reconnect()
        assertEquals("Kids room", vm.ui.value.tvName)
        vm.rename(tv, " ")
        assertNull(store.all().single().nickname)
        assertEquals("Bedroom", vm.ui.value.tvName)
    }

    @Test fun `tapping the connected TV on the list goes back without reconnecting`() {
        gateway.paired = true
        val tv = SavedTv("a1", "Bedroom", "10.0.0.5", TvPlatform.ANDROID_TV)
        store.saved = tv
        val vm = vm()
        assertEquals("a1", vm.ui.value.currentId)
        vm.openPicker()
        vm.chooseSaved(tv)
        assertFalse(vm.ui.value.pickerOpen)
        assertEquals(1, gateway.connections.size)
    }
}
