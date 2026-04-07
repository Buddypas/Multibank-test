package me.inflowsolutions.multibank.network.websocket

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class WebSocketReconnectionManagerImpl(
    private val coroutineScope: CoroutineScope,
    private val connect: suspend () -> Unit,
    private val reconnectDelayMillis: Long,
) : WebSocketReconnectionManager {
    private var reconnectJob: Job? = null
    private var reconnectCount = 0

    override fun reconnect() {
        reconnectJob?.cancel()
        reconnectJob = coroutineScope.launch {
            reconnectCount++
            delay(reconnectDelayMillis * reconnectCount)
            connect()
        }
    }

    override fun clear() {
        reconnectJob?.cancel()
        reconnectJob = null
        reconnectCount = 0
    }
}