package com.ritmotu.core.protocol.atv

import com.google.protobuf.InvalidProtocolBufferException
import com.ritmotu.core.data.connection.ConnectionError
import com.ritmotu.core.protocol.atv.proto.PairingEnvelope
import com.ritmotu.core.protocol.atv.proto.PairingStatus
import java.io.IOException
import java.net.InetSocketAddress
import java.net.SocketTimeoutException
import java.security.interfaces.RSAPublicKey
import javax.net.ssl.SSLException
import javax.net.ssl.SSLSocket
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * One ATV v2 pairing session on TLS :6467 (ADR-0004). [start] runs steps 1–3, after which the TV shows a
 * 6-hex-char code; [submitCode] checks it locally, sends the secret and pins the TV cert. Not thread-safe:
 * one caller drives one session. Nothing here logs the host, code, secret or cert.
 */
class AtvPairing(
    private val identity: ClientIdentity,
    private val pins: ServerPinStore,
    private val io: CoroutineDispatcher = Dispatchers.IO
) {
    private var socket: SSLSocket? = null
    private var trust: CapturingTrustManager? = null
    private var codeShownAt = 0L

    /** Connects and asks the TV to show a code. Returns `null` on success, else why it failed. */
    suspend fun start(host: String, port: Int = PAIRING_PORT): ConnectionError? = withContext(io) {
        close()
        val tm = CapturingTrustManager()
        try {
            val s = pairingSslContext(identity, tm).socketFactory.createSocket() as SSLSocket
            socket = s
            trust = tm
            s.connect(InetSocketAddress(host, port), STEP_TIMEOUT_MS)
            s.soTimeout = STEP_TIMEOUT_MS
            s.startHandshake()
            exchange(s, PairingMessages.request()) { it.hasRequestAck() }
            exchange(s, PairingMessages.option()) { it.hasOption() }
            exchange(s, PairingMessages.configuration()) { it.hasConfigurationAck() }
            codeShownAt = System.nanoTime()
            null
        } catch (expected: SSLException) {
            close()
            // Pairing pins nothing yet, so a TLS failure here means the peer does not speak our TLS (F10).
            ConnectionError.NOT_SUPPORTED
        } catch (e: IOException) {
            close()
            errorFor(e)
        }
    }

    /**
     * Sends the code the user typed. A code that fails the first-byte check returns
     * [ConnectionError.PAIRING_REJECTED] without a TV round trip and keeps the session open for a retry.
     * On success the TV cert pin is saved under [deviceId] and the session closes.
     */
    suspend fun submitCode(deviceId: String, code: String): ConnectionError? = withContext(io) {
        val s = socket
        val server = trust?.serverCert
        val expired = System.nanoTime() - codeShownAt > CODE_ENTRY_NANOS
        if (s == null || server == null || expired) {
            close()
            return@withContext ConnectionError.TIMEOUT
        }
        val serverKey = server.publicKey as RSAPublicKey
        val secret = PairingHash.secretFor(identity.publicKey, serverKey, code)
            ?: return@withContext ConnectionError.PAIRING_REJECTED
        try {
            exchange(s, PairingMessages.secret(secret)) { it.hasSecretAck() }
            pins.save(deviceId, spkiSha256(server))
            null
        } catch (e: IOException) {
            errorFor(e)
        } finally {
            secret.fill(0)
            close()
        }
    }

    /** Cancels the session. Safe to call more than once. */
    fun close() {
        runCatching { socket?.close() }
        socket = null
        trust = null
    }

    private fun exchange(s: SSLSocket, msg: PairingEnvelope, isExpected: (PairingEnvelope) -> Boolean) {
        s.outputStream.apply { write(VarintFraming.frame(msg.toByteArray())) }.flush()
        val reply = PairingEnvelope.parseFrom(VarintFraming.readFrame(s.inputStream))
        val failure = when {
            reply.protocolVersion != PairingMessages.PROTOCOL_VERSION -> ConnectionError.NOT_SUPPORTED
            reply.status != PairingStatus.PAIRING_STATUS_OK -> ConnectionError.PAIRING_REJECTED
            !isExpected(reply) -> ConnectionError.NOT_SUPPORTED
            else -> null
        }
        if (failure != null) throw PairingFailure(failure)
    }

    private class PairingFailure(val error: ConnectionError) : IOException(error.name)

    private fun errorFor(e: IOException): ConnectionError = when (e) {
        is PairingFailure -> e.error
        is SocketTimeoutException -> ConnectionError.TIMEOUT
        is SSLException -> ConnectionError.TLS_FAILURE
        is FrameException, is InvalidProtocolBufferException -> ConnectionError.NOT_SUPPORTED
        else -> ConnectionError.UNREACHABLE
    }

    companion object {
        const val PAIRING_PORT = 6467
        private const val STEP_TIMEOUT_MS = 10_000
        private const val CODE_ENTRY_NANOS = 120_000_000_000L
    }
}
