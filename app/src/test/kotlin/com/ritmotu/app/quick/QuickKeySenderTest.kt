package com.ritmotu.app.quick

import com.ritmotu.app.remote.ActiveSession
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
import java.security.KeyStoreException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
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

        override fun rename(id: String, nickname: String?) {
            tv = tv?.let { if (it.id == id) it.copy(nickname = nickname) else it }
        }

        override fun remove(id: String) {
            tv = null
        }
    }

    private val livingRoom = SavedTv("id-1", "Living room", "192.168.1.20", TvPlatform.ANDROID_TV)

    private fun TestScope.sender(
        gateway: TvGateway,
        store: SavedTvStore,
        session: ActiveSession = ActiveSession(),
        scope: CoroutineScope = backgroundScope
    ) = QuickKeySender(gateway, store, session, scope, LINGER)

    @Test
    fun `a queued press gives up within the press timeout`() = runTest {
        val gateway = FakeGateway { awaitCancellation() }
        val sender = sender(gateway, FakeStore(livingRoom))

        val first = async { sender.send(RemoteKey.VOL_UP) }
        val second = async { sender.send(RemoteKey.VOL_UP) }

        assertEquals(QuickResult.FAILED, second.await())
        assertTrue(currentTime <= QuickKeySender.PRESS_TIMEOUT_MS)
        assertEquals(QuickResult.FAILED, first.await())
    }

    @Test
    fun `a Keystore failure does not crash the press`() = runTest {
        val gateway = FakeGateway { throw KeyStoreException("locked") }
        val unchecked = FakeGateway { throw IllegalArgumentException("bad key") }

        assertEquals(QuickResult.FAILED, sender(gateway, FakeStore(livingRoom)).send(RemoteKey.POWER))
        assertEquals(QuickResult.FAILED, sender(unchecked, FakeStore(livingRoom)).send(RemoteKey.POWER))
    }

    @Test
    fun `reuses the remote screen session for the same TV`() = runTest {
        val gateway = FakeGateway { ConnectionState.Connected }
        val shared = FakeConnection { ConnectionState.Connected }.apply { state.value = ConnectionState.Connected }
        val session = ActiveSession().apply { publish(livingRoom.id, shared) }

        assertEquals(QuickResult.SENT, sender(gateway, FakeStore(livingRoom), session).send(RemoteKey.MUTE))

        assertEquals(listOf(RemoteKey.MUTE), shared.sent)
        assertTrue(gateway.connections.isEmpty())
        assertSame(shared, session.connectionFor(livingRoom.id))
    }

    @Test
    fun `opens its own session when the remote screen is on another TV`() = runTest {
        val gateway = FakeGateway { ConnectionState.Connected }
        val other = FakeConnection { ConnectionState.Connected }.apply { state.value = ConnectionState.Connected }
        val session = ActiveSession().apply { publish("other-tv", other) }

        assertEquals(QuickResult.SENT, sender(gateway, FakeStore(livingRoom), session).send(RemoteKey.MUTE))

        assertTrue(other.sent.isEmpty())
        assertEquals(listOf(RemoteKey.MUTE), gateway.connections.single().sent)
    }

    @Test
    fun `a Fire TV still waiting for Allow debugging asks to finish setup`() = runTest {
        val gateway = FakeGateway { ConnectionState.Error(ConnectionError.ACCESS_DENIED) }

        assertEquals(QuickResult.NEEDS_PAIRING, sender(gateway, FakeStore(livingRoom)).send(RemoteKey.POWER))
    }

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
