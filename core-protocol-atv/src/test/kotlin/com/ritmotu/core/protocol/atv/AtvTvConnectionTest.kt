package com.ritmotu.core.protocol.atv

import com.ritmotu.core.data.connection.ConnectionError
import com.ritmotu.core.data.connection.ConnectionState
import com.ritmotu.core.data.connection.RemoteKey
import com.ritmotu.core.protocol.atv.proto.ControlError
import com.ritmotu.core.protocol.atv.proto.ControlFrame
import com.ritmotu.core.protocol.atv.proto.ControlPingRequest
import com.ritmotu.core.protocol.atv.proto.ControlStart
import java.io.EOFException
import java.io.File
import java.io.IOException
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketException
import java.security.KeyStore
import java.security.MessageDigest
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import java.util.concurrent.CompletableFuture
import javax.net.ssl.KeyManager
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLException
import javax.net.ssl.SSLHandshakeException
import javax.net.ssl.SSLSocket
import javax.net.ssl.X509TrustManager
import kotlin.concurrent.thread
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Runs [AtvTvConnection] against a fake TV on a plain local socket; handshake failures also over JVM TLS. */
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

    /**
     * Opens real JVM TLS (1.2, so a client-cert alert lands inside the handshake) to a fake TV with a
     * throwaway EC cert. The client trusts only through [PinnedTrustManager]; [onVerified] runs after it passed.
     */
    private fun tlsOpenFailure(rejectClient: Boolean, onVerified: (tvSide: Socket) -> Unit = {}): Throwable? {
        val accepted = CompletableFuture<Socket>()
        val tv = thread {
            server.accept().use { raw ->
                accepted.complete(raw)
                raw.soTimeout = 5_000
                // autoClose = false: the raw socket outlives a failed handshake, so the alert is not lost to an RST.
                val tls = tvContext.socketFactory.createSocket(raw, null, raw.port, false) as SSLSocket
                tls.useClientMode = false
                tls.enabledProtocols = arrayOf("TLSv1.2")
                tls.needClientAuth = rejectClient
                runCatching { tls.startHandshake() }
                runCatching { raw.getInputStream().readBytes() }
            }
        }
        val open = AtvTvConnection.tlsOpener("127.0.0.1", server.localPort) { pinned ->
            val hook = object : X509TrustManager by pinned {
                override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {
                    pinned.checkServerTrusted(chain, authType)
                    onVerified(accepted.get())
                }
            }
            SSLContext.getInstance("TLS").apply { init(keyManagers, arrayOf(hook), null) }
        }
        val failure = runCatching { open(tvPin).close() }.exceptionOrNull()
        tv.join(5_000)
        return failure
    }

    @Test fun `TV dropping the socket after the pin verified is not a re-pair`() {
        val failure = tlsOpenFailure(rejectClient = false) { tvSide ->
            // Reset (RST) the TV side mid-handshake, after our pin check passed.
            tvSide.setSoLinger(true, 0)
            tvSide.close()
        }
        assertTrue("expected an IOException, got $failure", failure is IOException)
        assertFalse(failure is AtvTvConnection.RePairRequired)
    }

    @Test fun `TV rejecting our client cert is a re-pair`() {
        val failure = tlsOpenFailure(rejectClient = true)
        assertTrue("expected RePairRequired, got $failure", failure is AtvTvConnection.RePairRequired)
    }

    @Test fun `client cert alerts are told apart from resets and EOF`() {
        val boring = "error:10000416:SSL routines:OPENSSL_internal:SSLV3_ALERT_CERTIFICATE_UNKNOWN"
        assertTrue(tvRejectedClientCert(SSLHandshakeException(boring)))
        assertTrue(tvRejectedClientCert(SSLHandshakeException("Received fatal alert: bad_certificate")))
        assertFalse(tvRejectedClientCert(SSLException("Connection reset", SocketException("Connection reset"))))
        assertFalse(tvRejectedClientCert(SSLException("closed", EOFException("SSL peer shut down incorrectly"))))
        assertFalse(tvRejectedClientCert(SSLHandshakeException("Remote host terminated the handshake")))
        assertFalse(tvRejectedClientCert(SSLHandshakeException("Received fatal alert: handshake_failure")))
    }

    private companion object {
        const val PASS = "test-only"

        /** A throwaway TV key made with the JDK keytool, so no key material is checked in. */
        val tvKeys: KeyStore by lazy {
            val file = File.createTempFile("fake-tv", ".p12").apply { delete() }
            val keytool = File(System.getProperty("java.home"), "bin/keytool").path
            try {
                val p = ProcessBuilder(
                    keytool, "-genkeypair", "-keyalg", "EC", "-alias", "tv", "-dname", "CN=fake-tv", "-validity", "1",
                    "-storetype", "PKCS12", "-keystore", file.path, "-storepass", PASS, "-keypass", PASS
                ).redirectErrorStream(true).start()
                p.inputStream.readBytes()
                check(p.waitFor() == 0) { "keytool failed" }
                KeyStore.getInstance("PKCS12").apply { file.inputStream().use { load(it, PASS.toCharArray()) } }
            } finally {
                file.delete()
            }
        }
        val keyManagers: Array<KeyManager> by lazy {
            KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm())
                .apply { init(tvKeys, PASS.toCharArray()) }.keyManagers
        }

        /** The fake TV refuses every client cert, as a TV that forgot our pairing does. */
        val tvContext: SSLContext by lazy {
            val refuseClients = object : X509TrustManager {
                override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) =
                    throw CertificateException("unknown client")
                override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
                override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
            }
            SSLContext.getInstance("TLS").apply { init(keyManagers, arrayOf(refuseClients), null) }
        }
        val tvPin: ByteArray by lazy {
            MessageDigest.getInstance("SHA-256").digest(tvKeys.getCertificate("tv").publicKey.encoded)
        }
    }
}
