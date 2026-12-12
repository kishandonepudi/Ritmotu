package com.ritmotu.core.protocol.adb

import com.ritmotu.core.data.connection.ConnectionError
import com.ritmotu.core.data.connection.ConnectionState
import java.net.ServerSocket
import java.net.Socket
import kotlin.concurrent.thread
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Runs [AdbTvConnection] against fake non-ADB peers on a local socket (F10). */
class AdbTvConnectionTest {
    @get:Rule val tmp = TemporaryFolder()

    private val server = ServerSocket(0)

    @After fun tearDown() = server.close()

    private fun connection() = AdbTvConnection(
        "127.0.0.1",
        AdbKeyStore(tmp.root),
        server.localPort,
        Dispatchers.IO,
        AdbTvConnection::createDadb
    )

    private fun fakePeer(reply: (Socket) -> Unit) = thread {
        runCatching { server.accept().use(reply) }
    }

    private fun assertNotSupported() = runBlocking {
        val c = connection()
        c.connect()
        assertEquals(ConnectionState.Error(ConnectionError.NOT_SUPPORTED), c.state.value)
    }

    @Test fun `peer that sends garbage is not supported`() {
        fakePeer { it.getOutputStream().apply { write(ByteArray(64) { i -> (i * 37).toByte() }) }.flush() }
        assertNotSupported()
    }

    @Test fun `peer that speaks http is not supported`() {
        fakePeer { it.getOutputStream().apply { write("HTTP/1.1 400 Bad Request\r\n\r\n".toByteArray()) }.flush() }
        assertNotSupported()
    }

    @Test fun `peer that closes at once is not supported`() {
        fakePeer { }
        assertNotSupported()
    }

    @Test fun `malformed reply rejected by the client does not crash`() = runBlocking {
        val c = AdbTvConnection("127.0.0.1", AdbKeyStore(tmp.root), server.localPort, Dispatchers.IO) { _, _, _ ->
            error("bad message")
        }
        c.connect()
        assertEquals(ConnectionState.Error(ConnectionError.NOT_SUPPORTED), c.state.value)
    }

    @Test fun `refused port is not supported`() {
        server.close()
        assertNotSupported()
    }
}
