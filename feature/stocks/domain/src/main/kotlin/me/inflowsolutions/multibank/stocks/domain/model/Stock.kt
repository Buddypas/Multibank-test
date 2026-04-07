package me.inflowsolutions.multibank.stocks.domain.model

data class Stock(
    val symbol: String,
    val name: String,
    val description: String,
    val latestPrice: Double,
    val priceHistory: List<Double>,
) {
    val previousPrice get() = priceHistory.lastOrNull()

    companion object {
        const val MAX_HISTORY_SIZE = 50
    }
}