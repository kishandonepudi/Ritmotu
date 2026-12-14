package com.ritmotu.core.protocol.atv

import com.google.protobuf.InvalidProtocolBufferException
import com.ritmotu.core.data.connection.ConnectionError
import com.ritmotu.core.data.connection.ConnectionState
import com.ritmotu.core.data.connection.RemoteKey
import com.ritmotu.core.data.connection.TvConnection
import com.ritmotu.core.protocol.atv.proto.ControlFrame
import java.io.EOFException
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket
import java.net.SocketException
import java.net.SocketTimeoutException
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLException
import javax.net.ssl.SSLSocket
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

/** What we tell the TV about ourselves in `ControlConfigure`. Holds no user data. */
data class AtvClientInfo(val model: String, val vendor: String, val appVersion: String)

/**
 * Android TV / Google TV session on TLS :6466 (ADR-0004). It needs a pin saved by [AtvPairing]; without one,
 * or when the TV cert or our cert is no longer accepted, [connect] ends in [ConnectionState.PairingRequired].
 * Keys sent while not connected are dropped, not queued. Never logs the host, pin or typed text.
 *
 * Every change of [socket] and every state change after [connect] starts happens under [lock], so a drop,
 * a disconnect and a finishing connect cannot overwrite each other.
 */
class AtvTvConnection internal constructor(
    private val deviceId: String,
    private val pins: ServerPinStore,
    private val info: AtvClientInfo,
    private val io: CoroutineDispatcher,
    private val open: (pin: ByteArray) -> Socket
) : TvConnection {
    constructor(deviceId: String, host: String, identity: ClientIdentity, pins: ServerPinStore, info: AtvClientInfo) :
        this(deviceId, pins, info, Dispatchers.IO, tlsOpener(host, CONTROL_PORT) { controlSslContext(identity, it) })

    private val mutableState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    override val state: StateFlow<ConnectionState> = mutableState.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + io)
    private val connectMutex = Mutex()
    private val lock = Any()
    private val writeLock = Any()

    @Volatile private var socket: Socket? = null

    // Null until the TV opens a keyboard session in this connection; until then text goes as key presses.
    @Volatile private var ime: ImeCounters? = null

    override suspend fun connect() = connectMutex.withLock {
        if (mutableState.value == ConnectionState.Connected) return@withLock
        mutableState.value = ConnectionState.Connecting
        val result = try {
            withContext(io) { openSession() }
        } catch (e: CancellationException) {
            drop(ConnectionState.Disconnected)
            throw e
        }
        // A drop or a disconnect during the handshake has already moved the state on: keep theirs.
        synchronized(lock) { if (mutableState.value == ConnectionState.Connecting) mutableState.value = result }
    }

    override suspend fun send(key: RemoteKey) = write(ControlMessages.key(key))

    /** @throws IllegalArgumentException if [s] is longer than [ControlMessages.MAX_TEXT]. */
    override suspend fun sendText(s: String) {
        val counters = ime
        val keys = if (counters == null) ControlMessages.textAsKeys(s) else null
        if (keys != null) {
            keys.forEach { write(it) }
        } else {
            write(ControlMessages.text(s, counters?.ime ?: 0, counters?.field ?: 0))
        }
    }

    override suspend fun disconnect() = drop(ConnectionState.Disconnected)

    private suspend fun openSession(): ConnectionState {
        ime = null
        val pin = runCatching { pins.pin(deviceId) }.getOrNull() ?: return ConnectionState.PairingRequired
        var attached: Socket? = null
        return try {
            val s = open(pin)
            attach(s)
            attached = s
            val started = CompletableDeferred<Unit>()
            s.soTimeout = IDLE_TIMEOUT_MS
            scope.launch { readLoop(s, started) }
            withTimeout(START_TIMEOUT_MS) { started.await() }
            ConnectionState.Connected
        } catch (expected: Superseded) {
            ConnectionState.Disconnected
        } catch (expected: RePairRequired) {
            ConnectionState.PairingRequired
        } catch (expected: TimeoutCancellationException) {
            attached?.let { release(it, lost = false) }
            ConnectionState.Error(ConnectionError.TIMEOUT)
        } catch (expected: SSLException) {
            attached?.let { release(it, lost = false) }
            // Once open() returned, the pin was verified: a client-cert alert now (TLS 1.3) means the TV rejected us.
            if (attached != null && tvRejectedClientCert(expected)) {
                ConnectionState.PairingRequired
            } else {
                ConnectionState.Error(ConnectionError.TLS_FAILURE)
            }
        } catch (e: IOException) {
            attached?.let { release(it, lost = false) }
            ConnectionState.Error(errorFor(e))
        }
    }

    /** Makes [s] the current socket, or closes it if a disconnect or drop already moved the state on. */
    private fun attach(s: Socket) {
        val current = synchronized(lock) {
            (mutableState.value == ConnectionState.Connecting).also { if (it) socket = s }
        }
        if (!current) {
            runCatching { s.close() }
            throw Superseded()
        }
    }

    private suspend fun write(frame: ControlFrame) {
        val s = socket
        if (s == null || mutableState.value != ConnectionState.Connected) return
        withContext(io) {
            try {
                s.writeFrame(frame, writeLock)
            } catch (expected: IOException) {
                // A failed write means the session is gone; the state carries it, the bytes are dropped.
                release(s, lost = true)
            }
        }
    }

    // Blocking on purpose: closing the socket is what stops it.
    private fun readLoop(s: Socket, started: CompletableDeferred<Unit>) {
        try {
            val input = s.getInputStream()
            while (true) {
                val frame = ControlFrame.parseFrom(VarintFraming.readFrame(input))
                when {
                    frame.hasConfigure() ->
                        s.writeFrame(ControlMessages.configure(info.model, info.vendor, info.appVersion), writeLock)

                    frame.hasSetActive() -> s.writeFrame(ControlMessages.setActive(), writeLock)

                    frame.hasPingRequest() ->
                        s.writeFrame(ControlMessages.pingResponse(frame.pingRequest.value), writeLock)

                    frame.hasImeBatchEdit() ->
                        ime = ImeCounters(frame.imeBatchEdit.imeCounter, frame.imeBatchEdit.fieldCounter)

                    // A newly focused field brings its own counter; the IME counter only comes with a batch edit.
                    frame.hasImeKeyInject() ->
                        ime = ImeCounters(ime?.ime ?: 0, frame.imeKeyInject.textFieldStatus.counterField)

                    frame.hasImeShowRequest() ->
                        ime = ImeCounters(ime?.ime ?: 0, frame.imeShowRequest.textFieldStatus.counterField)

                    // `started` carries the TV's power state; the session is ready either way.
                    frame.hasStart() -> started.complete(Unit)

                    frame.hasError() -> throw TvReportedError()
                }
            }
        } catch (e: IOException) {
            if (!started.completeExceptionally(e)) release(s, lost = true)
        }
    }

    /**
     * Closes [s] if it is still the current socket. With [lost], the session also moves to
     * CONNECTION_LOST; without it the state is left to the caller.
     */
    private fun release(s: Socket, lost: Boolean) {
        synchronized(lock) {
            if (socket !== s) return@synchronized
            socket = null
            if (lost) mutableState.value = ConnectionState.Error(ConnectionError.CONNECTION_LOST)
        }
        runCatching { s.close() }
    }

    /** Moves to [next] and closes the current socket; the close (TLS close_notify) runs outside [lock]. */
    private fun drop(next: ConnectionState) {
        val s = synchronized(lock) {
            mutableState.value = next
            socket.also { socket = null }
        }
        runCatching { s?.close() }
    }

    private data class ImeCounters(val ime: Int, val field: Int)

    /** The TV cert no longer matches the pin, or the TV rejected our cert: the user must pair again. */
    internal class RePairRequired : IOException("re-pair required")

    /** A disconnect or drop happened while the socket was opening. */
    private class Superseded : IOException("superseded")

    companion object {
        const val CONTROL_PORT = 6466
        private const val CONNECT_TIMEOUT_MS = 3_000
        private const val HANDSHAKE_TIMEOUT_MS = 5_000
        private const val START_TIMEOUT_MS = 5_000L
        private const val IDLE_TIMEOUT_MS = 15_000

        /** [context] must trust only through the given [PinnedTrustManager]; tests inject a JVM context. */
        internal fun tlsOpener(
            host: String,
            port: Int,
            context: (PinnedTrustManager) -> SSLContext
        ): (ByteArray) -> Socket = { pin ->
            val trust = PinnedTrustManager(pin)
            val s = context(trust).socketFactory.createSocket() as SSLSocket
            try {
                s.connect(InetSocketAddress(host, port), CONNECT_TIMEOUT_MS)
                s.soTimeout = HANDSHAKE_TIMEOUT_MS
                s.startHandshake()
                s
            } catch (e: SSLException) {
                runCatching { s.close() }
                // A reset or EOF after the pin verified is a network glitch, not a reason to pair again.
                throw if (trust.mismatch || (trust.verified && tvRejectedClientCert(e))) RePairRequired() else e
            } catch (e: IOException) {
                runCatching { s.close() }
                throw e
            }
        }
    }
}

/** Alerts for a refused client cert; JDK spells them `bad_certificate`, BoringSSL `SSLV3_ALERT_BAD_CERTIFICATE`. */
private val CLIENT_CERT_ALERTS =
    listOf("certificate_unknown", "bad_certificate", "unknown_ca", "access_denied", "certificate_required")
private const val MAX_CAUSES = 8

/**
 * True when [e] is a fatal TLS alert by which the TV refused our client cert. A socket reset, EOF or close
 * anywhere in the cause chain is a network failure, never a rejection.
 */
internal fun tvRejectedClientCert(e: Throwable): Boolean {
    val chain = generateSequence(e) { it.cause }.take(MAX_CAUSES).toList()
    if (chain.any { it is SocketException || it is EOFException }) return false
    return chain.any { t ->
        t is SSLException && t.message.orEmpty().lowercase().let { m -> CLIENT_CERT_ALERTS.any { it in m } }
    }
}

/** Handshake failures only: once `started`, every read-loop failure is CONNECTION_LOST (retried). */
private fun errorFor(e: IOException): ConnectionError = when (e) {
    is SocketTimeoutException -> ConnectionError.TIMEOUT
    is SSLException -> ConnectionError.TLS_FAILURE
    is FrameException, is InvalidProtocolBufferException, is TvReportedError -> ConnectionError.NOT_SUPPORTED
    else -> ConnectionError.UNREACHABLE
}

/** Writes one frame; frames from the reader and from callers never interleave on the same socket. */
private fun Socket.writeFrame(frame: ControlFrame, lock: Any) = synchronized(lock) {
    getOutputStream().apply { write(VarintFraming.frame(frame.toByteArray())) }.flush()
}

/** The TV sent an error frame. */
private class TvReportedError : IOException("tv error")
