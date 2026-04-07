package me.inflowsolutions.multibank.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.serialization.json.Json
import me.inflowsolutions.multibank.data.model.StockPriceUpdate
import me.inflowsolutions.multibank.domain.StockRepository
import me.inflowsolutions.multibank.domain.model.Stock
import me.inflowsolutions.multibank.network.di.AppScope
import me.inflowsolutions.multibank.network.websocket.WebSocketConnection
import me.inflowsolutions.multibank.network.websocket.WebSocketState
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.collections.plus

// TODO: Observable in-memory cache
@Singleton
class StockRepositoryImpl @Inject constructor(
    private val wsConnection: WebSocketConnection,
    @AppScope private val coroutineScope: CoroutineScope,
) : StockRepository {
    private val service: StockPriceService by lazy {
        StockPriceService(wsConnection)
    }

    private val stocksFlow = MutableStateFlow(Stocks.all.associateBy { it.symbol })
    private var stockJob: Job? = null

    init {
        wsConnection.state.onEach { state ->
            when (state) {
                WebSocketState.Connected -> service.start { symbol -> stocksFlow.value[symbol]?.latestPrice }
                is WebSocketState.Disconnected -> service.stop()
                WebSocketState.Connecting,
                WebSocketState.Disconnecting -> Unit
            }
        }.launchIn(coroutineScope)
    }

    override fun observeStocks(): Flow<List<Stock>> {
        return stocksFlow.map { it.values.sortedByDescending { stock -> stock.latestPrice } }
    }

    override fun observeStock(symbol: String): Flow<Stock?> {
        return stocksFlow.map { stockMap ->
            stockMap.filterKeys { it == symbol }.values.firstOrNull()
        }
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
                    Json.decodeFromString<StockPriceUpdate>(message)
                }.onFailure {
                    Timber.e(it, "Failed to parse incoming message")
                }.getOrNull()?.let { update ->
                    updatePrice(update.symbol, update.price)
                }
            }.launchIn(coroutineScope)
    }

    override fun stopObservingStocks() {
        service.stop()
        wsConnection.disconnect()
        stockJob?.cancel()
        stockJob = null
    }

    private fun updatePrice(symbol: String, newPrice: Double) {
        stocksFlow.update { currentMap ->
            val existing = currentMap[symbol] ?: return@update currentMap

            val new = existing.copy(
                priceHistory = existing.priceHistory + existing.latestPrice,
                latestPrice = newPrice
            )
            currentMap + (symbol to new)
        }
    }

    private suspend fun startService() {
        service.start { symbol -> stocksFlow.value[symbol]?.latestPrice }
    }
}