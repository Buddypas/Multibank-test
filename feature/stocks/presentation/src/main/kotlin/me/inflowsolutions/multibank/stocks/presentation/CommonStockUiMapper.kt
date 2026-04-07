package me.inflowsolutions.multibank.stocks.presentation

import androidx.compose.ui.graphics.Color
import me.inflowsolutions.multibank.stocks.domain.model.Stock
import me.inflowsolutions.multibank.stocks.presentation.model.StockUiModel
import javax.inject.Inject
import kotlin.math.abs

class CommonStockUiMapper @Inject constructor(
    private val priceFormatter: PriceFormatter,
) {
    operator fun invoke(stock: Stock): StockUiModel {
        val previousPrice = stock.previousPrice

        val (changeValue, formattedChangePercent) = previousPrice?.let {
            val change = (stock.latestPrice - it)
            val percent = getPercentChange(it, change)
            change to percent
        } ?: (0.0 to null)

        val iconColor = IconColors[abs(stock.symbol.hashCode()) % IconColors.size]

        return StockUiModel(
            symbol = stock.symbol,
            name = stock.name,
            formattedPrice = priceFormatter.format(stock.latestPrice),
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
            Color(0xFF5C6BC0), // Indigo
            Color(0xFF42A5F5), // Blue
            Color(0xFF26A69A), // Teal
            Color(0xFF66BB6A), // Green
            Color(0xFFAB47BC), // Purple
            Color(0xFFEF5350), // Red
            Color(0xFFFFA726), // Orange
            Color(0xFF8D6E63), // Brown
            Color(0xFFEC407A), // Pink
            Color(0xFF7E57C2), // Deep Purple
            Color(0xFF29B6F6), // Light Blue
            Color(0xFF26C6DA), // Cyan
            Color(0xFFD4E157), // Lime
            Color(0xFFFFCA28), // Amber
            Color(0xFF78909C), // Blue Grey
        )
    }
}