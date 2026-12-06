package com.ritmotu.core.data.connection

/** The state of a [TvConnection]. Holds no addresses, keys or user text, so it is safe to log. */
sealed interface ConnectionState {
    /** No session is open. */
    data object Disconnected : ConnectionState

    /** A session is being opened. */
    data object Connecting : ConnectionState

    /** The TV asks for pairing (for example a code shown on screen) before it accepts keys. */
    data object PairingRequired : ConnectionState

    /** The session is open and accepts keys. */
    data object Connected : ConnectionState

    /** The session failed for a typed [reason]. */
    data class Error(val reason: ConnectionError) : ConnectionState
}

/** Why a [TvConnection] failed. A closed set on purpose: no free text that could carry an IP or a PIN. */
enum class ConnectionError {
    /** The TV did not answer within the timeout. */
    TIMEOUT,

    /** The TV refused the connection or is not reachable on the LAN. */
    UNREACHABLE,

    /** The TLS handshake failed or the pinned certificate did not match. */
    TLS_FAILURE,

    /** The pairing code was wrong or the pairing was cancelled on the TV. */
    PAIRING_REJECTED,

    /** The TV denied access (for example "Allow debugging" was declined). */
    ACCESS_DENIED,

    /** The device does not support the protocol (F10). */
    NOT_SUPPORTED,

    /** The session was open and then dropped. */
    CONNECTION_LOST,

    /** Any other failure. */
    UNKNOWN
}
