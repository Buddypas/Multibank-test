package me.inflowsolutions.multibank.network.websocket

import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.DefaultClientWebSocketSession
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.websocket.CloseReason
import io.ktor.websocket.Frame
import io.ktor.websocket.close
import io.ktor.websocket.readReason
import io.ktor.websocket.readText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import me.inflowsolutions.multibank.network.di.AppScope
import me.inflowsolutions.multibank.network.websocket.WebSocketState.DisconnectReason
import timber.log.Timber
import javax.inject.Inject

// TODO: Network observation if time allows
class WebSocketConnectionImpl @Inject constructor(
    private val httpClient: HttpClient,
    @AppScope private val coroutineScope: CoroutineScope
) : WebSocketConnection {
    private var session: DefaultClientWebSocketSession? = null
    private val connectionState = MutableStateFlow<WebSocketState>(WebSocketState.Disconnected())
    override val state: StateFlow<WebSocketState> = connectionState

    override val incomingMessageFlow = MutableSharedFlow<String>(
        replay = 1,
        extraBufferCapacity = 10,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    override fun connect() {
        coroutineScope.launch {
            if (connectionState.value == WebSocketState.Connecting || connectionState.value == WebSocketState.Connected) {
                return@launch
            }
            connectionState.value = WebSocketState.Connecting

            runCatching {
                httpClient.webSocket(urlString = "wss://echo.websocket.org") {
                    Timber.d("WSConnection: connected")
                    session = this
                    connectionState.value = WebSocketState.Connected
                    handleIncomingMessages()
                }
            }.onFailure { ex ->
                Timber.e("WSConnection: failed to connect: ${ex.stackTraceToString()}")
                disconnect(ex)
                // TODO: Reconnect
            }
        }
    }

    override fun disconnect(exception: Throwable?) {
        coroutineScope.launch {
            if (connectionState.value is WebSocketState.Disconnected || connectionState.value == WebSocketState.Disconnecting) {
                return@launch
            }
            connectionState.value = WebSocketState.Disconnecting
            val reasonCode = if (exception == null) {
                CloseReason.Codes.NORMAL
            } else {
                CloseReason.Codes.INTERNAL_ERROR
            }

            session?.close(CloseReason(code = reasonCode, message = exception?.message.orEmpty()))
            val disconnectReason =
                if (exception == null) DisconnectReason.Manual else DisconnectReason.Error(exception)
            connectionState.value = WebSocketState.Disconnected(disconnectReason)
            Timber.d("WSConnection: disconnected - reason $disconnectReason")
        }
    }

    override fun isConnected(): Boolean {
        return connectionState.value is WebSocketState.Connected
    }

    override fun sendRawMessage(message: String) {
        if(!isConnected()) {
            Timber.e("WSConnection: cannot send message when socket is not connected")
            return
        }
        coroutineScope.launch {
            Timber.d("WSConnection: sending $message}")
            session?.send(Frame.Text(message))
        }
    }

    private suspend fun DefaultClientWebSocketSession.handleIncomingMessages() {
        for (message in incoming) {
            when (message) {
                is Frame.Close -> {
                    Timber.e("WSConnection: closed by server - ${message.readReason()}}")
                    session = null
                    connectionState.value =
                        WebSocketState.Disconnected(DisconnectReason.ServerClosed)
                    // TODO: Check if reconnection needed
                }

                is Frame.Text -> {
                    Timber.d("WSConnection: server sent $message}")
                    incomingMessageFlow.emit(message.readText())
                }

                else -> {
                    Timber.d("WSConnection: incoming $message}")
                }
            }
        }
    }
}