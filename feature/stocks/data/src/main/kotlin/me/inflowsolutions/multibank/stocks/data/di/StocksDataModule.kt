package me.inflowsolutions.multibank.stocks.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import me.inflowsolutions.multibank.stocks.data.StockRepositoryImpl
import me.inflowsolutions.multibank.stocks.domain.StockRepository

@Module
@InstallIn(SingletonComponent::class)
abstract class StocksDataBindingModule {
    @Binds
    abstract fun bindStockRepository(
        stockRepositoryImpl: StockRepositoryImpl
    ): StockRepository
}