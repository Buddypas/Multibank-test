package me.inflowsolutions.multibank.network.websocket

sealed interface WebSocketState {
    data object Connecting : WebSocketState
    data object Connected : WebSocketState
    data object Disconnecting : WebSocketState
    data object Disconnected : WebSocketState
}