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
    private class FakeConnection(private val pinned: () -> Boolean) : TvConnection {
        val sent = mutableListOf<RemoteKey>()
        override val state = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)

        override suspend fun connect() {
            state.value = if (pinned()) ConnectionState.Connected else ConnectionState.PairingRequired
        }

        override suspend fun send(key: RemoteKey) {
            if (state.value == ConnectionState.Connected) sent += key
        }

        override suspend fun sendText(s: String) = Unit

        override suspend fun disconnect() {
            state.value = ConnectionState.Disconnected
        }
    }

    private class FakeGateway : TvGateway {
        var paired = false
        val connections = mutableListOf<FakeConnection>()
        var found = listOf(DiscoveredTv("Living room", "192.168.1.20", TvPlatform.ANDROID_TV))

        override fun scan(): Flow<List<DiscoveredTv>> = flowOf(found)

        override fun connection(tv: SavedTv): TvConnection = FakeConnection { paired }.also { connections += it }

        override suspend fun startPairing(host: String): ConnectionError? = null

        override suspend fun submitCode(deviceId: String, code: String): ConnectionError? =
            if (code == "ABC123") null.also { paired = true } else ConnectionError.PAIRING_REJECTED

        override fun cancelPairing() = Unit
    }

    private class FakeStore(var saved: SavedTv? = null) : SavedTvStore {
        override fun last() = saved

        override fun idFor(host: String, platform: TvPlatform) = "id-$host"

        override fun save(tv: SavedTv) {
            saved = tv
        }
    }

    private val gateway = FakeGateway()
    private val store = FakeStore()

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun `starts disconnected with no saved TV`() {
        val vm = RemoteViewModel(gateway, store)
        assertEquals(ConnectionState.Disconnected, vm.ui.value.connection)
        assertTrue(gateway.connections.isEmpty())
    }

    @Test fun `picker lists found TVs and choosing one asks for pairing`() {
        val vm = RemoteViewModel(gateway, store)
        vm.openPicker()
        assertEquals(gateway.found, vm.ui.value.found)
        vm.choose(gateway.found.first())
        assertFalse(vm.ui.value.pickerOpen)
        assertEquals("Living room", store.saved?.name)
        assertEquals(ConnectionState.PairingRequired, vm.ui.value.connection)
        assertEquals(PairingUi(awaitingCode = true), vm.ui.value.pairing)
    }

    @Test fun `wrong code keeps the dialog, right code connects and keys are sent`() {
        val vm = RemoteViewModel(gateway, store)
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
        val vm = RemoteViewModel(gateway, store)
        assertEquals(ConnectionState.Connected, vm.ui.value.connection)
        assertEquals("Bedroom", vm.ui.value.tvName)
    }

    @Test fun `switching TVs quickly closes every earlier connection`() {
        gateway.paired = true
        val vm = RemoteViewModel(gateway, store)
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
        val vm = RemoteViewModel(gateway, store)
        assertFalse(vm.chooseManual("not-an-ip", TvPlatform.FIRE_TV))
        assertFalse(vm.chooseManual("300.1.1.1", TvPlatform.FIRE_TV))
        assertTrue(vm.chooseManual(" 192.168.1.9 ", TvPlatform.FIRE_TV))
        vm.confirmFireSetup()
        assertEquals("192.168.1.9", store.saved?.host)
    }

    @Test fun `Fire TV shows setup steps first and connects only after Connect`() {
        gateway.paired = true
        val vm = RemoteViewModel(gateway, store)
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
        val vm = RemoteViewModel(gateway, store)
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
}
