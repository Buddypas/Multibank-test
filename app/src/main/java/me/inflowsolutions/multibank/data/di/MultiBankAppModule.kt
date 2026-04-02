package me.inflowsolutions.multibank.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import me.inflowsolutions.multibank.data.StockRepositoryImpl
import me.inflowsolutions.multibank.domain.StockRepository

@Module
@InstallIn(SingletonComponent::class)
abstract class MultiBankAppModule {

    @Binds
    abstract fun bindStockRepository(
        analyticsServiceImpl: StockRepositoryImpl
    ): StockRepository
}