package me.inflowsolutions.multibank.network.websocket

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface WebSocketConnection {
    val state: StateFlow<WebSocketState>
    val incomingMessageFlow: Flow<String>

    fun triggerConnect()
    fun triggerDisconnect()
    fun isConnected(): Boolean
    fun isDisconnected(): Boolean
    suspend fun sendRawMessage(message: String)
}