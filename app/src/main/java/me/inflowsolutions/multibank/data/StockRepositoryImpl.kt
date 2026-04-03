package me.inflowsolutions.multibank.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import me.inflowsolutions.multibank.domain.model.Stock
import me.inflowsolutions.multibank.domain.StockRepository
import javax.inject.Inject
import kotlin.random.Random

class StockRepositoryImpl @Inject constructor() : StockRepository {
    override fun observeStocks(): Flow<List<Stock>> {
        return flowOf(AllStocks)
    }

    private companion object {
        val AllStocks = listOf(
            "AAPL" to "Apple Inc.",
            "MSFT" to "Microsoft Corporation",
            "GOOGL" to "Alphabet Inc.",
            "AMZN" to "Amazon.com Inc.",
            "NVDA" to "NVIDIA Corporation",
            "META" to "Meta Platforms Inc.",
            "TSLA" to "Tesla Inc.",
            "BRK.B" to "Berkshire Hathaway Inc.",
            "JPM" to "JPMorgan Chase & Co.",
            "V" to "Visa Inc.",
            "UNH" to "UnitedHealth Group Inc.",
            "MA" to "Mastercard Inc.",
            "HD" to "The Home Depot Inc.",
            "PG" to "Procter & Gamble Co.",
            "JNJ" to "Johnson & Johnson",
            "COST" to "Costco Wholesale Corporation",
            "ABBV" to "AbbVie Inc.",
            "CRM" to "Salesforce Inc.",
            "NFLX" to "Netflix Inc.",
            "AMD" to "Advanced Micro Devices Inc.",
            "PEP" to "PepsiCo Inc.",
            "KO" to "The Coca-Cola Company",
            "ADBE" to "Adobe Inc.",
            "INTC" to "Intel Corporation",
            "DIS" to "The Walt Disney Company",
        ).map { (symbol, name) -> generateStock(symbol, name) }

        private fun generateStock(symbol: String, name: String): Stock {
            val price = Random.nextDouble(50.0, 500.0)
            val previousPrice = price + Random.nextDouble(-10.0, 10.0)
            return Stock(symbol, name, price, previousPrice)
        }
    }
}