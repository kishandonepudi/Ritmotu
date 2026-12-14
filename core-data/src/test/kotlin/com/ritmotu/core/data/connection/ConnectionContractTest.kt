package com.ritmotu.core.data.connection

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConnectionContractTest {
    @Test
    fun `RemoteKey is exactly the F5 key list`() {
        val f5 = listOf(
            "UP", "DOWN", "LEFT", "RIGHT", "OK", "BACK", "HOME", "MENU",
            "VOL_UP", "VOL_DOWN", "MUTE", "POWER", "PLAY_PAUSE", "REWIND", "FAST_FORWARD",
            "ASSISTANT"
        )
        assertEquals(f5, RemoteKey.entries.map { it.name })
    }

    @Test
    fun `TvPlatform has both supported families`() {
        assertEquals(listOf("ANDROID_TV", "FIRE_TV"), TvPlatform.entries.map { it.name })
    }

    @Test
    fun `error carries only a typed reason`() {
        val error = ConnectionState.Error(ConnectionError.TIMEOUT)
        assertEquals("Error(reason=TIMEOUT)", error.toString())
    }

    @Test
    fun `fake starts disconnected and connects`() = runTest {
        val connection = FakeTvConnection()
        assertEquals(ConnectionState.Disconnected, connection.state.value)
        connection.connect()
        assertEquals(ConnectionState.Connected, connection.state.value)
    }

    @Test
    fun `fake records keys and text while connected`() = runTest {
        val connection = FakeTvConnection()
        connection.connect()
        connection.send(RemoteKey.OK)
        connection.sendText("abc")
        assertEquals(listOf(RemoteKey.OK), connection.sentKeys)
        assertEquals(listOf("abc"), connection.sentText)
    }

    @Test
    fun `fake rejects keys when not connected`() = runTest {
        val connection = FakeTvConnection(ConnectionState.Error(ConnectionError.ACCESS_DENIED))
        connection.connect()
        val result = runCatching { connection.send(RemoteKey.HOME) }
        assertTrue(result.isFailure)
        assertTrue(connection.sentKeys.isEmpty())
    }

    @Test
    fun `disconnect is idempotent`() = runTest {
        val connection = FakeTvConnection()
        connection.connect()
        connection.disconnect()
        connection.disconnect()
        assertEquals(ConnectionState.Disconnected, connection.state.value)
    }
}
