package me.inflowsolutions.multibank.network.websocket

interface WebSocketReconnectionManager {
    fun reconnect()
    fun clear()
}