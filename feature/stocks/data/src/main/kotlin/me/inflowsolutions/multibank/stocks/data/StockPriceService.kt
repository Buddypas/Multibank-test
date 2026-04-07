package me.inflowsolutions.multibank.stocks.data

import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json
import me.inflowsolutions.multibank.network.websocket.WebSocketConnection
import me.inflowsolutions.multibank.stocks.data.model.StockPriceUpdateDto
import kotlin.math.roundToInt
import kotlin.random.Random

internal class StockPriceService(
    private val webSocketConnection: WebSocketConnection,
    private val json: Json,
) {
    suspend fun sendPriceUpdates(priceProvider: (String) -> Double?) {
        for (symbol in Stocks.all.map { it.symbol }) {
            val currentPrice = priceProvider(symbol) ?: continue
            val newPrice = generateNewPrice(currentPrice)
            val update = StockPriceUpdateDto(symbol, newPrice)
            webSocketConnection.sendRawMessage(json.encodeToString(update))
        }
        delay(PRICE_UPDATE_PERIOD)
    }

    private fun generateNewPrice(currentPrice: Double): Double {
        val min = currentPrice * 0.95
        val max = currentPrice * 1.05
        return (Random.nextDouble(min, max) * 100.0).roundToInt() / 100.0
    }

    private companion object {
        const val PRICE_UPDATE_PERIOD = 2000L
    }
}
