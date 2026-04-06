package me.inflowsolutions.multibank.data.model

import kotlinx.serialization.Serializable

@Serializable
data class StockPriceUpdate(
    val symbol: String,
    val price: Double,
)
