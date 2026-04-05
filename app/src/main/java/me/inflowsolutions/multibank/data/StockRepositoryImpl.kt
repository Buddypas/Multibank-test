package me.inflowsolutions.multibank.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import me.inflowsolutions.multibank.domain.StockRepository
import me.inflowsolutions.multibank.domain.model.Stock
import me.inflowsolutions.multibank.network.di.AppScope
import me.inflowsolutions.multibank.network.websocket.WebSocketConnection
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StockRepositoryImpl @Inject constructor(
    private val wsConnection: WebSocketConnection,
    @AppScope private val coroutineScope: CoroutineScope,
) : StockRepository {
    private val stocksFlow = MutableStateFlow(Stocks.all)
    private var stockJob: Job? = null

    override fun observeStocks(): Flow<List<Stock>> {
        return stocksFlow
    }

    override fun startObservingStocks() {
        if(wsConnection.isConnected() && stockJob?.isActive == true) {
            return
        }

        wsConnection.connect()
        stockJob?.cancel()
        stockJob = wsConnection.incomingMessageFlow
            .onEach {
                // TODO: Add mapping to Stock object
            }.launchIn(coroutineScope)
    }

    override fun stopObservingStocks() {
        wsConnection.disconnect()
        stockJob?.cancel()
        stockJob = null
    }
}