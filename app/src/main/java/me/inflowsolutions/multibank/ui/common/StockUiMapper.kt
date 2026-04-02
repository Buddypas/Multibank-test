package me.inflowsolutions.multibank.ui.common

import me.inflowsolutions.multibank.domain.model.Stock
import me.inflowsolutions.multibank.ui.model.StockUiModel
import javax.inject.Inject

class StockUiMapper @Inject constructor() {
    operator fun invoke(stock: Stock): StockUiModel {
        return StockUiModel(symbol = stock.symbol, name = stock.name)
    }
}