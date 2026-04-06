package me.inflowsolutions.multibank.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import me.inflowsolutions.multibank.data.StockRepositoryImpl
import me.inflowsolutions.multibank.data.UserSettingsRepositoryImpl
import me.inflowsolutions.multibank.domain.StockRepository
import me.inflowsolutions.multibank.domain.UserSettingsRepository

@Module
@InstallIn(SingletonComponent::class)
abstract class MultiBankAppModule {

    @Binds
    abstract fun bindStockRepository(
        analyticsServiceImpl: StockRepositoryImpl
    ): StockRepository

    @Binds
    abstract fun bindUserSettingsRepository(
        userSettingsRepositoryImpl: UserSettingsRepositoryImpl
    ): UserSettingsRepository
}