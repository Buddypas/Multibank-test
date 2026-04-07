package me.inflowsolutions.multibank.ui.screens.detail

import me.inflowsolutions.multibank.domain.model.Stock
import me.inflowsolutions.multibank.ui.common.CommonStockUiMapper
import javax.inject.Inject

class DetailUiMapper @Inject constructor(
    private val stockUiMapper: CommonStockUiMapper,
) {
    operator fun invoke(stock: Stock?): DetailContract.UiState {
        if (stock == null) return DetailContract.UiState.Loading

        val allPrices = stock.priceHistory + stock.latestPrice

        return DetailContract.UiState.Content(
            stock = stockUiMapper(stock),
            description = stock.description,
            open = stock.priceHistory.firstOrNull()?.let { "$%.2f".format(it) } ?: "-.--",
            high = "$%.2f".format(allPrices.max()),
            low = "$%.2f".format(allPrices.min()),
        )
    }
}