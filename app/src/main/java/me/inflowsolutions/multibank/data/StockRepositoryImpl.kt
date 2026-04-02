package me.inflowsolutions.multibank.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import me.inflowsolutions.multibank.domain.model.Stock
import me.inflowsolutions.multibank.domain.StockRepository
import javax.inject.Inject

class StockRepositoryImpl @Inject constructor() : StockRepository {
    override fun observeStocks(): Flow<List<Stock>> {
        return flowOf(AllStocks)
    }

    private companion object {
        val AllStocks = listOf(
            Stock("AAPL", "Apple Inc."),
            Stock("MSFT", "Microsoft Corporation"),
            Stock("GOOGL", "Alphabet Inc."),
            Stock("AMZN", "Amazon.com Inc."),
            Stock("NVDA", "NVIDIA Corporation"),
            Stock("META", "Meta Platforms Inc."),
            Stock("TSLA", "Tesla Inc."),
            Stock("BRK.B", "Berkshire Hathaway Inc."),
            Stock("JPM", "JPMorgan Chase & Co."),
            Stock("V", "Visa Inc."),
            Stock("UNH", "UnitedHealth Group Inc."),
            Stock("MA", "Mastercard Inc."),
            Stock("HD", "The Home Depot Inc."),
            Stock("PG", "Procter & Gamble Co."),
            Stock("JNJ", "Johnson & Johnson"),
            Stock("COST", "Costco Wholesale Corporation"),
            Stock("ABBV", "AbbVie Inc."),
            Stock("CRM", "Salesforce Inc."),
            Stock("NFLX", "Netflix Inc."),
            Stock("AMD", "Advanced Micro Devices Inc."),
            Stock("PEP", "PepsiCo Inc."),
            Stock("KO", "The Coca-Cola Company"),
            Stock("ADBE", "Adobe Inc."),
            Stock("INTC", "Intel Corporation"),
            Stock("DIS", "The Walt Disney Company"),
        )
    }
}