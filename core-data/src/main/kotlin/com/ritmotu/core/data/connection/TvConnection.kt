package com.ritmotu.core.data.connection

import kotlinx.coroutines.flow.StateFlow

/**
 * A control session with one TV (ADR-0001). Each protocol module (`core-protocol-atv`, `core-protocol-adb`)
 * provides its own implementation; features only see this contract.
 *
 * All functions are main-safe, apply their own timeouts and report failures through [state].
 */
interface TvConnection {
    /** The current session state. Starts as [ConnectionState.Disconnected]. */
    val state: StateFlow<ConnectionState>

    /** Opens the session. Ends in [ConnectionState.Connected], [ConnectionState.PairingRequired] or an error. */
    suspend fun connect()

    /** Sends one key press. Must only be called in [ConnectionState.Connected]. */
    suspend fun send(key: RemoteKey)

    /** Types [s] on the TV. Implementations must never log [s]. */
    suspend fun sendText(s: String)

    /** Closes the session and moves to [ConnectionState.Disconnected]. Safe to call more than once. */
    suspend fun disconnect()
}
