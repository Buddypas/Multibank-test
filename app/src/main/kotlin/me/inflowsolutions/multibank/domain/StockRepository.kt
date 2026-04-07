package me.inflowsolutions.multibank.domain

import kotlinx.coroutines.flow.Flow
import me.inflowsolutions.multibank.domain.model.Stock

interface StockRepository {
    fun observeStocks(): Flow<List<Stock>>
    fun observeStock(symbol: String): Flow<Stock?>
    fun observeIsConnected(): Flow<Boolean>
    fun startObservingStocks()
    fun stopObservingStocks()
}