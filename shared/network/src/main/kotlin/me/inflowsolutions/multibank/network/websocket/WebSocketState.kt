package me.inflowsolutions.multibank.network.websocket

sealed interface WebSocketState {
    data object Connecting : WebSocketState
    data object Connected : WebSocketState
    data object Disconnecting : WebSocketState
    data class Disconnected(val reason: DisconnectReason = DisconnectReason.Manual) : WebSocketState

    sealed interface DisconnectReason {
        data object Manual : DisconnectReason
        data object ServerClosed : DisconnectReason
        data class Error(val throwable: Throwable) : DisconnectReason
//        data object MaxReconnectAttemptsReached : DisconnectReason
    }
}