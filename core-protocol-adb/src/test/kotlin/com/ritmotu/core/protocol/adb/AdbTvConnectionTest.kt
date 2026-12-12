package com.ritmotu.core.protocol.adb

import com.ritmotu.core.data.connection.ConnectionError
import com.ritmotu.core.data.connection.ConnectionState
import dadb.AdbConnectException
import dadb.AdbKeyPair
import dadb.Dadb
import java.net.ConnectException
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

/** Runs [AdbTvConnection] against fake peers on a local socket (F10: only definite signals are unsupported). */
class AdbTvConnectionTest {
    @get:Rule val tmp = TemporaryFolder()

    private val server = ServerSocket(0)

    @After fun tearDown() = server.close()

    private fun connection(factory: (String, Int, AdbKeyPair) -> Dadb = AdbTvConnection::createDadb) =
        AdbTvConnection("127.0.0.1", AdbKeyStore(tmp.root, ::FakeAead), server.localPort, Dispatchers.IO, factory)

    private fun fakePeer(reply: (Socket) -> Unit) = thread {
        runCatching { server.accept().use(reply) }
    }

    private fun assertReason(expected: ConnectionError, c: AdbTvConnection = connection()) = runBlocking {
        c.connect()
        assertEquals(ConnectionState.Error(expected), c.state.value)
    }

    private fun failingWith(cause: Throwable) = connection { _, _, _ -> throw AdbConnectException("connect", cause) }

    @Test fun `peer that sends garbage then hangs up is a lost connection`() {
        fakePeer { it.getOutputStream().apply { write(ByteArray(64) { i -> (i * 37).toByte() }) }.flush() }
        assertReason(ConnectionError.CONNECTION_LOST)
    }

    @Test fun `peer that resets at once is a lost connection`() {
        fakePeer { }
        assertReason(ConnectionError.CONNECTION_LOST)
    }

    @Test fun `refused port is not supported`() {
        val refused = ConnectException("connect failed: ECONNREFUSED (Connection refused)")
        assertReason(ConnectionError.NOT_SUPPORTED, failingWith(refused))
    }

    @Test fun `other connect failures are unreachable`() {
        val noNet = ConnectException("connect failed: ENETUNREACH (Network is unreachable)")
        assertReason(ConnectionError.UNREACHABLE, failingWith(noNet))
    }

    @Test fun `malformed reply rejected by the client does not crash`() {
        assertReason(ConnectionError.NOT_SUPPORTED, connection { _, _, _ -> error("bad message") })
    }
}
