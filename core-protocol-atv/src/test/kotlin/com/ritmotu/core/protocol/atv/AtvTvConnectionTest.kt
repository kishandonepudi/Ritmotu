package com.ritmotu.core.protocol.atv

import com.ritmotu.core.data.connection.ConnectionError
import com.ritmotu.core.data.connection.ConnectionState
import com.ritmotu.core.data.connection.RemoteKey
import com.ritmotu.core.protocol.atv.proto.ControlError
import com.ritmotu.core.protocol.atv.proto.ControlFrame
import com.ritmotu.core.protocol.atv.proto.ControlPingRequest
import com.ritmotu.core.protocol.atv.proto.ControlStart
import java.net.ServerSocket
import java.net.Socket
import javax.net.ssl.SSLHandshakeException
import kotlin.concurrent.thread
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

/** Runs [AtvTvConnection] against a fake TV on a plain local socket (TLS is covered on device). */
class AtvTvConnectionTest {
    private val server = ServerSocket(0)
    private val pins = object : ServerPinStore {
        var stored: ByteArray? = byteArrayOf(1)
        override fun pin(deviceId: String) = stored
        override fun save(deviceId: String, spkiSha256: ByteArray) = Unit
        override fun remove(deviceId: String) = Unit
    }
    private val info = AtvClientInfo("model", "vendor", "1.0")

    private fun connection() =
        AtvTvConnection("id", pins, info, Dispatchers.IO) { Socket("127.0.0.1", server.localPort) }

    @After fun tearDown() = server.close()

    private fun Socket.send(frame: ControlFrame) =
        getOutputStream().apply { write(VarintFraming.frame(frame.toByteArray())) }.flush()

    private fun Socket.receive(): ControlFrame = ControlFrame.parseFrom(VarintFraming.readFrame(getInputStream()))

    /** Plays the TV side of the handshake and returns the frames the client sent after it. */
    private fun fakeTv(afterStart: (Socket) -> Unit) = thread {
        server.accept().use { tv ->
            tv.send(ControlMessages.configure("tv", "tv", "1"))
            check(tv.receive().hasConfigure())
            tv.send(ControlMessages.setActive())
            check(tv.receive().hasSetActive())
            tv.send(ControlFrame.newBuilder().setStart(ControlStart.newBuilder().setStarted(true)).build())
            afterStart(tv)
        }
    }

    @Test fun `no pin means pairing is required`() = runBlocking {
        pins.stored = null
        val c = connection()
        c.connect()
        assertEquals(ConnectionState.PairingRequired, c.state.value)
    }

    @Test fun `handshake connects, answers pings and sends keys`() = runBlocking {
        var ping: ControlFrame? = null
        var key: ControlFrame? = null
        val tv = fakeTv { s ->
            s.send(ControlFrame.newBuilder().setPingRequest(ControlPingRequest.newBuilder().setValue(42)).build())
            ping = s.receive()
            key = s.receive()
        }
        val c = connection()
        c.connect()
        assertEquals(ConnectionState.Connected, c.state.value)
        c.send(RemoteKey.HOME)
        tv.join(5_000)
        assertEquals(42, ping?.pingResponse?.value)
        assertEquals(3, key?.keyInject?.keyCode)
        c.disconnect()
        assertEquals(ConnectionState.Disconnected, c.state.value)
    }

    @Test fun `TV closing the session reports connection lost`() = runBlocking {
        fakeTv { }
        val c = connection()
        c.connect()
        val lost = withTimeout(5_000) { c.state.first { it is ConnectionState.Error } }
        assertEquals(ConnectionState.Error(ConnectionError.CONNECTION_LOST), lost)
    }

    @Test fun `TV error before start is not supported`() = runBlocking {
        thread {
            server.accept().use { tv ->
                tv.send(ControlFrame.newBuilder().setError(ControlError.newBuilder().setValue(true)).build())
                runCatching { tv.receive() }
            }
        }
        val c = connection()
        c.connect()
        assertEquals(ConnectionState.Error(ConnectionError.NOT_SUPPORTED), c.state.value)
    }

    @Test fun `unreachable TV is reported`() = runBlocking {
        server.close()
        val c = connection()
        c.connect()
        assertEquals(ConnectionState.Error(ConnectionError.UNREACHABLE), c.state.value)
    }

    @Test fun `peer that sends non-protocol bytes is not supported`() = runBlocking {
        thread {
            server.accept().use { peer ->
                peer.getOutputStream().apply { write(byteArrayOf(3, -1, -1, -1)) }.flush()
                runCatching { peer.getInputStream().read() }
            }
        }
        val c = connection()
        c.connect()
        assertEquals(ConnectionState.Error(ConnectionError.NOT_SUPPORTED), c.state.value)
    }

    @Test fun `TLS handshake reset without a pin mismatch stays a TLS failure`() = runBlocking {
        val c = AtvTvConnection("id", pins, info, Dispatchers.IO) { throw SSLHandshakeException("connection reset") }
        c.connect()
        assertEquals(ConnectionState.Error(ConnectionError.TLS_FAILURE), c.state.value)
    }

    @Test fun `error frame after start is a lost connection, so it is retried`() = runBlocking {
        fakeTv { s ->
            s.send(ControlFrame.newBuilder().setError(ControlError.newBuilder().setValue(true)).build())
            runCatching { s.receive() }
        }
        val c = connection()
        c.connect()
        val lost = withTimeout(5_000) { c.state.first { it is ConnectionState.Error } }
        assertEquals(ConnectionState.Error(ConnectionError.CONNECTION_LOST), lost)
    }

    @Test fun `pin mismatch is never reported as not supported`() = runBlocking {
        val c = AtvTvConnection("id", pins, info, Dispatchers.IO) { throw AtvTvConnection.RePairRequired() }
        c.connect()
        assertEquals(ConnectionState.PairingRequired, c.state.value)
    }
}
