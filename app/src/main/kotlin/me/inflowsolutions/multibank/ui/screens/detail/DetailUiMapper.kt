package me.inflowsolutions.multibank.ui.screens.detail

import me.inflowsolutions.multibank.stocks.domain.model.Stock
import me.inflowsolutions.multibank.stocks.presentation.CommonStockUiMapper
import me.inflowsolutions.multibank.stocks.presentation.PriceFormatter
import javax.inject.Inject

class DetailUiMapper @Inject constructor(
    private val stockUiMapper: CommonStockUiMapper,
    private val priceFormatter: PriceFormatter,
) {
    operator fun invoke(stock: Stock?): DetailContract.UiState {
        if (stock == null) return DetailContract.UiState.Loading

        val allPrices = stock.priceHistory + stock.latestPrice

        return DetailContract.UiState.Content(
            stock = stockUiMapper(stock),
            description = stock.description,
            open = stock.priceHistory.firstOrNull()?.let { priceFormatter.format(it) } ?: "-.--",
            high = priceFormatter.format(allPrices.max()),
            low = priceFormatter.format(allPrices.min()),
        )
    }
}