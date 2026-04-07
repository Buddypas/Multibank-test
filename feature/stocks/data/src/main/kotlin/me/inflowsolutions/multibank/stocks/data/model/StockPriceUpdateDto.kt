package me.inflowsolutions.multibank.stocks.data.model

import kotlinx.serialization.Serializable

@Serializable
data class StockPriceUpdateDto(
    val symbol: String,
    val price: Double,
)
