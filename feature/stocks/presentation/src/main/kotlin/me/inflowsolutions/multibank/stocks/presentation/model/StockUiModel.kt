package me.inflowsolutions.multibank.stocks.presentation.model

import androidx.compose.ui.graphics.Color

data class StockUiModel(
    val symbol: String,
    val name: String,
    val formattedPrice: String,
    val changeValue: Double,
    val changePercent: String?,
    val iconColor: Color,
)