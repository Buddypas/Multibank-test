package me.inflowsolutions.multibank.network.websocket

import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.DefaultClientWebSocketSession
import io.ktor.client.plugins.websocket.webSocketSession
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
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.isActive
import me.inflowsolutions.multibank.kotlin.AppScope
import timber.log.Timber
import javax.inject.Inject

class WebSocketConnectionImpl @Inject constructor(
    private val httpClient: HttpClient,
    @AppScope private val coroutineScope: CoroutineScope
) : WebSocketConnection {
    private var session: DefaultClientWebSocketSession? = null
    private val reconnectionManager = WebSocketReconnectionManagerImpl(
        coroutineScope,
        this::connect,
        WebSocketConfig.ReconnectDelayMillis

    )
    private val shouldConnect = MutableStateFlow(false)

    private val _state = MutableStateFlow<WebSocketState>(WebSocketState.Disconnected)
    override val state: StateFlow<WebSocketState> = _state

    override val incomingMessageFlow = MutableSharedFlow<String>(
        replay = 1,
        extraBufferCapacity = 10,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    init {
        shouldConnect
            .onEach { shouldBeConnected ->
                if (shouldBeConnected && isDisconnected()) {
                    connect()
                } else if (!shouldBeConnected && isConnected()) {
                    disconnect()
                }
            }.launchIn(coroutineScope)
    }

    override fun triggerConnect() {
        if (isConnected()) return

        shouldConnect.value = true
    }

    override fun triggerDisconnect() {
        if (isDisconnected()) return

        shouldConnect.value = false
    }

    override fun isConnected() = _state.value is WebSocketState.Connected
    override fun isDisconnected() = _state.value is WebSocketState.Disconnected

    override suspend fun sendRawMessage(message: String) {
        if (!isConnected()) {
            Timber.e("WSConnection: cannot send message when socket is not connected")
            return
        }
        
        runCatching {
            Timber.i("WSConnection: sending $message")
            session?.send(Frame.Text(message))
        }.onFailure { ex ->
            Timber.e("WSConnection: failed to send message: ${ex.stackTraceToString()}")
        }
    }

    private suspend fun connect() {
        if (_state.value == WebSocketState.Connecting || isConnected()) {
            return
        }

        _state.value = WebSocketState.Connecting
        runCatching {
            httpClient.webSocketSession(WebSocketConfig.WsUrl)
                .also { session = it }
                .let { socket ->
                    if (socket.isActive) {
                        _state.value = WebSocketState.Connected
                        reconnectionManager.clear()
                        handleIncomingMessages()
                    } else {
                        Timber.e("WSConnection: failed to connect: socket inactive")
                        _state.value = WebSocketState.Disconnected
                    }
                }
        }.onFailure { ex ->
            Timber.e("WSConnection: failed to connect: ${ex.stackTraceToString()}")
            _state.value = WebSocketState.Disconnected
            disconnect()
            reconnectIfNeeded()
        }
    }

    private suspend fun disconnect() {
        if (_state.value == WebSocketState.Disconnecting || isDisconnected()) {
            return
        }

        _state.value = WebSocketState.Disconnecting
        session?.close(CloseReason(code = CloseReason.Codes.NORMAL, message = "Normal closure"))
        _state.value = WebSocketState.Disconnected
        session = null
        reconnectionManager.clear()
    }

    private fun handleIncomingMessages() {
        session
            ?.incoming
            ?.receiveAsFlow()
            ?.onEach { message ->
                when (message) {
                    is Frame.Close -> {
                        Timber.e("WSConnection: closed by server - ${message.readReason()}}")
                        session = null
                        _state.value = WebSocketState.Disconnected
                        reconnectIfNeeded()
                    }

                    is Frame.Text -> {
                        Timber.i("WSConnection: server sent $message}")
                        incomingMessageFlow.emit(message.readText())
                    }

                    else -> {
                        Timber.i("WSConnection: incoming $message}")
                    }
                }
            }
            ?.catch { ex ->
                Timber.e("WSConnection: incoming stream failed: ${ex.stackTraceToString()}")
                triggerDisconnect()
            }
            ?.launchIn(coroutineScope)
    }

    private fun reconnectIfNeeded() {
        if(shouldConnect.value) {
            reconnectionManager.reconnect()
        }
    }
}