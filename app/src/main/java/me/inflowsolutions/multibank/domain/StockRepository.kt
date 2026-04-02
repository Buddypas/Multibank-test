package me.inflowsolutions.multibank.domain

import me.inflowsolutions.multibank.domain.model.Stock

interface StockRepository {
    fun getStocks(): List<Stock>
}