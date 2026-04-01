package me.inflowsolutions.multibank.domain

import me.inflowsolutions.multibank.domain.Stock

interface StockRepository {
    fun getStocks(): List<Stock>
}