package me.inflowsolutions.multibank.network.websocket

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface WebSocketConnection {
    val state: StateFlow<WebSocketState>
    val incomingMessageFlow: Flow<String>

    fun connect()
    fun disconnect(exception: Throwable? = null)
    fun isConnected(): Boolean
    suspend fun sendRawMessage(message: String)
}