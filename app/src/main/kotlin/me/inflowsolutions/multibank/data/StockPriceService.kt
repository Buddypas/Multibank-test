package me.inflowsolutions.multibank.data

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.serialization.json.Json
import me.inflowsolutions.multibank.data.model.StockPriceUpdate
import me.inflowsolutions.multibank.network.websocket.WebSocketConnection
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

internal class StockPriceService(private val webSocketConnection: WebSocketConnection) {
    private var isRunning = false

    suspend fun start(priceProvider: (String) -> Double?) {
        if(isRunning) return
        isRunning = true

        while(currentCoroutineContext().isActive && isRunning) {
            for (symbol in Stocks.all.map { it.symbol }) {
                val currentPrice = priceProvider(symbol) ?: continue
                val newPrice = generateNewPrice(currentPrice)
                val update = StockPriceUpdate(symbol, newPrice)
                webSocketConnection.sendRawMessage(Json.encodeToString(update))
            }
            delay(PriceUpdatePeriod)
        }
    }

    fun stop() {
        isRunning = false
    }

    private fun generateNewPrice(currentPrice: Double): Double {
        val min = currentPrice * 0.95
        val max = currentPrice * 1.05
        return Math.round(Random.nextDouble(min, max) * 100.0) / 100.0
    }

    private companion object {
        const val PriceUpdatePeriod = 2000L
    }
}
