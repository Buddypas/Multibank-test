package me.inflowsolutions.multibank.ui.model

data class StockUiModel(
    val symbol: String,
    val name: String,
    val price: Double,
    val changeValue: Double,
    val changePercent: String?,
    val iconColor: Long,
)