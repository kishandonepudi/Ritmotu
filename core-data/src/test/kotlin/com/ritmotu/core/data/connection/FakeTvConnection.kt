package com.ritmotu.core.data.connection

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** In-memory [TvConnection] for tests. [connectResult] is the state that [connect] ends in. */
class FakeTvConnection(var connectResult: ConnectionState = ConnectionState.Connected) : TvConnection {
    private val mutableState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    override val state: StateFlow<ConnectionState> = mutableState.asStateFlow()

    /** Keys accepted while connected, in order. */
    val sentKeys = mutableListOf<RemoteKey>()

    /** Text accepted while connected, in order. */
    val sentText = mutableListOf<String>()

    override suspend fun connect() {
        mutableState.value = ConnectionState.Connecting
        mutableState.value = connectResult
    }

    override suspend fun send(key: RemoteKey) {
        check(state.value == ConnectionState.Connected) { "not connected" }
        sentKeys += key
    }

    override suspend fun sendText(s: String) {
        check(state.value == ConnectionState.Connected) { "not connected" }
        sentText += s
    }

    override suspend fun disconnect() {
        mutableState.value = ConnectionState.Disconnected
    }
}
