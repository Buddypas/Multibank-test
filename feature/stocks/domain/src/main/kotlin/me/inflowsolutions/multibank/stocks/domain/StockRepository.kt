package me.inflowsolutions.multibank.stocks.domain

import kotlinx.coroutines.flow.Flow
import me.inflowsolutions.multibank.stocks.domain.model.Stock

interface StockRepository {
    fun observeStocks(): Flow<List<Stock>>
    fun observeStock(symbol: String): Flow<Stock?>
    fun observeIsConnected(): Flow<Boolean>
    fun startObservingStocks()
    fun stopObservingStocks()
}