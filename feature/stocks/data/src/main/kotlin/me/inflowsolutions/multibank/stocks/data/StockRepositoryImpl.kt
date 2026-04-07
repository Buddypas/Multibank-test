package me.inflowsolutions.multibank.stocks.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import me.inflowsolutions.multibank.kotlin.AppScope
import me.inflowsolutions.multibank.network.websocket.WebSocketConnection
import me.inflowsolutions.multibank.network.websocket.WebSocketState
import me.inflowsolutions.multibank.stocks.data.model.StockPriceUpdateDto
import me.inflowsolutions.multibank.stocks.domain.StockRepository
import me.inflowsolutions.multibank.stocks.domain.model.Stock
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

// TODO: Observable in-memory cache
@Singleton
class StockRepositoryImpl @Inject constructor(
    private val wsConnection: WebSocketConnection,
    @AppScope private val coroutineScope: CoroutineScope,
    private val json: Json,
) : StockRepository {
    private val service: StockPriceService by lazy {
        StockPriceService(wsConnection, json)
    }

    private val stocksFlow = MutableStateFlow(Stocks.all.associateBy { it.symbol })
    private var stockJob: Job? = null
    private var serviceJob: Job? = null

    init {
        wsConnection.state.onEach { state ->
            when (state) {
                WebSocketState.Connected -> startPriceService()
                is WebSocketState.Disconnected -> stopPriceService()
                WebSocketState.Connecting,
                WebSocketState.Disconnecting -> Unit
            }
        }.launchIn(coroutineScope)
    }

    override fun observeStocks(): Flow<List<Stock>> {
        return stocksFlow.map { it.values.sortedByDescending { stock -> stock.latestPrice } }
    }

    override fun observeStock(symbol: String): Flow<Stock?> {
        return stocksFlow.map { stockMap -> stockMap[symbol] }
    }

    override fun observeIsConnected(): Flow<Boolean> {
        return wsConnection.state.map { it is WebSocketState.Connected }
    }

    override fun startObservingStocks() {
        if (wsConnection.isConnected() && stockJob?.isActive == true) {
            return
        }

        wsConnection.connect()
        stockJob?.cancel()
        stockJob = wsConnection.incomingMessageFlow
            .onEach { message ->
                runCatching {
                    json.decodeFromString<StockPriceUpdateDto>(message)
                }.onFailure {
                    Timber.e(it, "Failed to parse incoming message")
                }.getOrNull()?.let { update ->
                    updatePrice(update.symbol, update.price)
                }
            }.launchIn(coroutineScope)
    }

    override fun stopObservingStocks() {
        stopPriceService()
        wsConnection.disconnect()
        stockJob?.cancel()
        stockJob = null
    }

    private fun updatePrice(symbol: String, newPrice: Double) {
        stocksFlow.update { currentMap ->
            val existing = currentMap[symbol] ?: return@update currentMap

            val new = existing.copy(
                priceHistory = (existing.priceHistory + existing.latestPrice).takeLast(MaxHistorySize),
                latestPrice = newPrice
            )
            currentMap + (symbol to new)
        }
    }

    private fun startPriceService() {
        if (serviceJob?.isActive == true) return

        serviceJob = coroutineScope.launch {
            while (isActive) {
                service.sendPriceUpdates { symbol -> stocksFlow.value[symbol]?.latestPrice }
            }
        }
    }

    private fun stopPriceService() {
        serviceJob?.cancel()
        serviceJob = null
    }

    private companion object {
        const val MaxHistorySize = 50
    }
}