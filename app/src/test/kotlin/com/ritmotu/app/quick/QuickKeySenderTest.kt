package com.ritmotu.app.quick

import com.ritmotu.app.remote.SavedTv
import com.ritmotu.app.remote.SavedTvStore
import com.ritmotu.app.remote.TvGateway
import com.ritmotu.core.data.connection.ConnectionError
import com.ritmotu.core.data.connection.ConnectionState
import com.ritmotu.core.data.connection.RemoteKey
import com.ritmotu.core.data.connection.TvConnection
import com.ritmotu.core.data.connection.TvPlatform
import com.ritmotu.core.discovery.DiscoveredTv
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class QuickKeySenderTest {
    private class FakeConnection(private val connectTo: suspend () -> ConnectionState) : TvConnection {
        override val state = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
        val sent = mutableListOf<RemoteKey>()
        var connects = 0
        var disconnects = 0

        override suspend fun connect() {
            connects++
            state.value = connectTo()
        }

        override suspend fun send(key: RemoteKey) {
            check(state.value == ConnectionState.Connected)
            sent += key
        }

        override suspend fun sendText(s: String) = Unit

        override suspend fun disconnect() {
            disconnects++
            state.value = ConnectionState.Disconnected
        }
    }

    private class FakeGateway(private val connectTo: suspend () -> ConnectionState) : TvGateway {
        val connections = mutableListOf<FakeConnection>()

        override fun scan(): Flow<List<DiscoveredTv>> = emptyFlow()

        override fun lanAvailable(): Flow<Boolean> = emptyFlow()

        override fun connection(tv: SavedTv): TvConnection = FakeConnection(connectTo).also { connections += it }

        override suspend fun startPairing(host: String): ConnectionError? = null

        override suspend fun submitCode(deviceId: String, code: String): ConnectionError? = null

        override fun cancelPairing() = Unit

        override fun forget(tv: SavedTv) = Unit

        override fun clearAllData() = true
    }

    private class FakeStore(var tv: SavedTv?) : SavedTvStore {
        override fun all(): List<SavedTv> = listOfNotNull(tv)

        override fun last(): SavedTv? = tv

        override fun idFor(host: String, platform: TvPlatform): String = "id"

        override fun save(tv: SavedTv) {
            this.tv = tv
        }

        override fun remove(id: String) {
            tv = null
        }
    }

    private val livingRoom = SavedTv("id-1", "Living room", "192.168.1.20", TvPlatform.ANDROID_TV)

    private fun TestScope.sender(gateway: TvGateway, store: SavedTvStore, scope: CoroutineScope = backgroundScope) =
        QuickKeySender(gateway, store, scope, LINGER)

    @Test
    fun `no saved TV is a no-op with feedback`() = runTest {
        val gateway = FakeGateway { ConnectionState.Connected }

        val result = sender(gateway, FakeStore(null)).send(RemoteKey.POWER)

        assertEquals(QuickResult.NO_TV, result)
        assertTrue(gateway.connections.isEmpty())
    }

    @Test
    fun `sends the key and closes the session after the linger`() = runTest {
        val gateway = FakeGateway { ConnectionState.Connected }
        val sender = sender(gateway, FakeStore(livingRoom))

        assertEquals(QuickResult.SENT, sender.send(RemoteKey.VOL_UP))
        assertEquals(QuickResult.SENT, sender.send(RemoteKey.VOL_UP))

        val connection = gateway.connections.single()
        assertEquals(listOf(RemoteKey.VOL_UP, RemoteKey.VOL_UP), connection.sent)
        assertEquals(1, connection.connects)
        advanceTimeBy(LINGER + 1)
        runCurrent()
        assertEquals(1, connection.disconnects)
    }

    @Test
    fun `a failed connect reports failure, closes and retries fresh next time`() = runTest {
        val gateway = FakeGateway { ConnectionState.Error(ConnectionError.UNREACHABLE) }
        val sender = sender(gateway, FakeStore(livingRoom))

        assertEquals(QuickResult.FAILED, sender.send(RemoteKey.POWER))
        assertEquals(QuickResult.FAILED, sender.send(RemoteKey.POWER))

        assertEquals(2, gateway.connections.size)
        assertTrue(gateway.connections.all { it.disconnects == 1 && it.sent.isEmpty() })
    }

    @Test
    fun `a connect that throws does not crash`() = runTest {
        val gateway = FakeGateway { throw IOException("refused") }

        assertEquals(QuickResult.FAILED, sender(gateway, FakeStore(livingRoom)).send(RemoteKey.MUTE))
    }

    @Test
    fun `a connect that hangs times out as a failure`() = runTest {
        val gateway = FakeGateway { awaitCancellation() }

        assertEquals(QuickResult.FAILED, sender(gateway, FakeStore(livingRoom)).send(RemoteKey.HOME))
    }

    @Test
    fun `a TV that needs pairing asks the user to open the app`() = runTest {
        val gateway = FakeGateway { ConnectionState.PairingRequired }

        assertEquals(QuickResult.NEEDS_PAIRING, sender(gateway, FakeStore(livingRoom)).send(RemoteKey.POWER))
        assertEquals(1, gateway.connections.single().disconnects)
    }

    @Test
    fun `press reports the result to the callback`() = runTest {
        var got: QuickResult? = null

        sender(FakeGateway { ConnectionState.Connected }, FakeStore(null)).press(RemoteKey.POWER) { got = it }
        runCurrent()

        assertEquals(QuickResult.NO_TV, got)
    }

    private companion object {
        const val LINGER = 5_000L
    }
}
