package me.inflowsolutions.multibank.data.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import me.inflowsolutions.multibank.data.StockRepositoryImpl
import me.inflowsolutions.multibank.data.UserSettingsRepositoryImpl
import me.inflowsolutions.multibank.domain.StockRepository
import me.inflowsolutions.multibank.domain.UserSettingsRepository
import me.inflowsolutions.multibank.network.di.AppScope
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MultiBankAppModule {
    @Singleton
    @Provides
    @AppScope
    fun provideAppScope(): CoroutineScope {
        return CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class MultiBankBindingAppModule {
    @Binds
    abstract fun bindStockRepository(
        stockRepositoryImpl: StockRepositoryImpl
    ): StockRepository

    @Binds
    abstract fun bindUserSettingsRepository(
        userSettingsRepositoryImpl: UserSettingsRepositoryImpl
    ): UserSettingsRepository
}