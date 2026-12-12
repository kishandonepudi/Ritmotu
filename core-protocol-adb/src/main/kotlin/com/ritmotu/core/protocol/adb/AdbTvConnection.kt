package com.ritmotu.core.protocol.adb

import android.system.ErrnoException
import android.system.OsConstants
import com.ritmotu.core.data.connection.ConnectionError
import com.ritmotu.core.data.connection.ConnectionState
import com.ritmotu.core.data.connection.RemoteKey
import com.ritmotu.core.data.connection.TvConnection
import dadb.AdbAuthException
import dadb.AdbConnectException
import dadb.AdbKeyPair
import dadb.AdbShellStream
import dadb.AdbTimeoutException
import dadb.Dadb
import java.io.EOFException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Fire TV session over ADB/TCP :5555 (ADR-0002). Keeps one long-lived `shell:` stream and writes only
 * [AdbCommand]s from [AdbCommandBuilder] to it. Never logs the host, the key or typed text.
 *
 * A refused port (ADB debugging off, or Vega OS with no ADB) or a malformed ADB reply
 * ends in [ConnectionError.NOT_SUPPORTED] (F10, ADR-0002), which the caller does not retry.
 */
class AdbTvConnection internal constructor(
    private val host: String,
    private val keyStore: AdbKeyStore,
    private val port: Int,
    private val ioDispatcher: CoroutineDispatcher,
    private val dadbFactory: (String, Int, AdbKeyPair) -> Dadb
) : TvConnection {
    constructor(host: String, keyStore: AdbKeyStore) :
        this(host, keyStore, DEFAULT_PORT, Dispatchers.IO, ::createDadb)

    private val mutableState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    override val state: StateFlow<ConnectionState> = mutableState.asStateFlow()

    private val mutex = Mutex()

    @Volatile private var dadb: Dadb? = null

    @Volatile private var shell: AdbShellStream? = null

    override suspend fun connect() {
        mutex.withLock {
            if (mutableState.value == ConnectionState.Connected) return
            mutableState.value = ConnectionState.Connecting
            mutableState.value =
                try {
                    // The long timeout gives the user time to accept "Allow debugging" on the TV.
                    blockingWithTimeout(HANDSHAKE_TIMEOUT_MS) {
                        val client = dadbFactory(host, port, keyStore.loadOrCreate())
                        dadb = client
                        shell = client.openShell()
                    }
                    ConnectionState.Connected
                } catch (e: IOException) {
                    closeQuietly()
                    ConnectionState.Error(e.toConnectionError())
                } catch (expected: IllegalStateException) {
                    // A malformed reply that the ADB client rejects without an IOException.
                    closeQuietly()
                    ConnectionState.Error(ConnectionError.NOT_SUPPORTED)
                } catch (expected: IllegalArgumentException) {
                    closeQuietly()
                    ConnectionState.Error(ConnectionError.NOT_SUPPORTED)
                }
        }
    }

    override suspend fun send(key: RemoteKey) = write(AdbCommandBuilder.keyEvent(key))

    /** @throws IllegalArgumentException if [s] fails [AdbCommandBuilder.text] validation. */
    override suspend fun sendText(s: String) = write(AdbCommandBuilder.text(s))

    /** Opens an app by package name. @throws IllegalArgumentException for an invalid package name. */
    suspend fun launch(pkg: String) = write(AdbCommandBuilder.launch(pkg))

    override suspend fun disconnect() {
        // Close first so a pending handshake fails fast and releases the lock.
        closeQuietly()
        mutex.withLock {
            closeQuietly()
            mutableState.value = ConnectionState.Disconnected
        }
    }

    private suspend fun write(command: AdbCommand) {
        mutex.withLock {
            val stream = shell ?: return
            try {
                blockingWithTimeout(WRITE_TIMEOUT_MS) { stream.write(command.line + "\n") }
            } catch (_: IOException) {
                // TODO(RIT-014): reconnect with backoff (ADR-0002) once the spike latency is measured.
                closeQuietly()
                mutableState.value = ConnectionState.Error(ConnectionError.CONNECTION_LOST)
            }
        }
    }

    /** Runs blocking socket I/O; a watchdog closes the client on timeout, since socket reads ignore interrupts. */
    private suspend fun blockingWithTimeout(timeoutMs: Long, block: () -> Unit) = withContext(ioDispatcher) {
        coroutineScope {
            val fired = AtomicBoolean(false)
            val watchdog =
                launch {
                    delay(timeoutMs)
                    fired.set(true)
                    closeQuietly()
                }
            try {
                block()
            } catch (e: IOException) {
                throw if (fired.get()) AdbTimeoutException("timeout", e) else e
            } finally {
                watchdog.cancel()
            }
        }
    }

    private fun closeQuietly() {
        val oldShell = shell
        val oldDadb = dadb
        shell = null
        dadb = null
        runCatching { oldShell?.close() }
        runCatching { oldDadb?.close() }
    }

    private fun IOException.toConnectionError(): ConnectionError = when (this) {
        is AdbTimeoutException -> ConnectionError.TIMEOUT

        is AdbAuthException -> ConnectionError.ACCESS_DENIED

        is AdbConnectException ->
            when (val root = rootCause()) {
                is SocketTimeoutException -> ConnectionError.TIMEOUT

                // Only a definite refusal (no ADB on :5555: debugging off, or Vega OS) is unsupported.
                is ConnectException ->
                    if (root.isRefused()) ConnectionError.NOT_SUPPORTED else ConnectionError.UNREACHABLE

                // The peer hung up or reset mid-handshake: may be a blip, so let the caller retry.
                is EOFException, is SocketException -> ConnectionError.CONNECTION_LOST

                else -> ConnectionError.UNREACHABLE
            }

        else -> ConnectionError.UNKNOWN
    }

    internal companion object {
        const val DEFAULT_PORT = 5555
        const val CONNECT_TIMEOUT_MS = 3_000
        const val HANDSHAKE_TIMEOUT_MS = 30_000L
        const val WRITE_TIMEOUT_MS = 2_000L

        fun createDadb(host: String, port: Int, keyPair: AdbKeyPair): Dadb =
            Dadb.create(host, port, keyPair, connectTimeout = CONNECT_TIMEOUT_MS)
    }
}

/** The first cause that is not an ADB wrapper; coroutine stack-trace recovery can add wrapper copies. */
private fun Throwable.rootCause(): Throwable? =
    generateSequence(cause) { it.cause }.firstOrNull { it !is AdbConnectException }

private fun Throwable.isRefused(): Boolean = generateSequence(this) { it.cause }.any {
    (it is ErrnoException && it.errno == OsConstants.ECONNREFUSED) ||
        it.message.orEmpty().contains("ECONNREFUSED")
}
