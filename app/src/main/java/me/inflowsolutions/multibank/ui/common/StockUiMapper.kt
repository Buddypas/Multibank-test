package me.inflowsolutions.multibank.ui.common

import me.inflowsolutions.multibank.domain.model.Stock
import me.inflowsolutions.multibank.ui.model.StockUiModel
import javax.inject.Inject
import kotlin.math.abs

class StockUiMapper @Inject constructor() {
    operator fun invoke(stock: Stock): StockUiModel {
        val changeValue = stock.price - stock.previousPrice
        val formattedChangePercent = getPercentChange(stock.previousPrice, changeValue)
        val iconColor = IconColors[abs(stock.symbol.hashCode()) % IconColors.size]

        return StockUiModel(
            symbol = stock.symbol,
            name = stock.name,
            price = stock.price,
            changeValue = changeValue,
            changePercent = formattedChangePercent,
            iconColor = iconColor,
        )
    }

    private fun getPercentChange(previousPrice: Double, changeValue: Double): String? {
        val previous = previousPrice.takeUnless { it == 0.0 } ?: return null

        val percentage = (changeValue / previous) * 100
        val sign = if (percentage >= 0) "+" else ""
        return "$sign%.2f%%".format(percentage)
    }

    private companion object {
        val IconColors = listOf(
            0xFF5C6BC0, // Indigo
            0xFF42A5F5, // Blue
            0xFF26A69A, // Teal
            0xFF66BB6A, // Green
            0xFFAB47BC, // Purple
            0xFFEF5350, // Red
            0xFFFFA726, // Orange
            0xFF8D6E63, // Brown
            0xFFEC407A, // Pink
            0xFF7E57C2, // Deep Purple
            0xFF29B6F6, // Light Blue
            0xFF26C6DA, // Cyan
            0xFFD4E157, // Lime
            0xFFFFCA28, // Amber
            0xFF78909C, // Blue Grey
        )
    }
}