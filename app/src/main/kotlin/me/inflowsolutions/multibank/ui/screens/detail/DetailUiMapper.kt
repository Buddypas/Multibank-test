package me.inflowsolutions.multibank.ui.screens.detail

import me.inflowsolutions.multibank.domain.model.Stock
import me.inflowsolutions.multibank.ui.common.CommonStockUiMapper
import javax.inject.Inject

class DetailUiMapper @Inject constructor(
    private val stockUiMapper: CommonStockUiMapper,
) {
    operator fun invoke(stock: Stock?): DetailContract.UiState {
        return if (stock == null) DetailContract.UiState.Loading
        else DetailContract.UiState.Content(stockUiMapper(stock), stock.description)
    }
}