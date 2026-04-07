package me.inflowsolutions.multibank.settings.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import me.inflowsolutions.multibank.settings.domain.UserSettingsRepository

@Module
@InstallIn(SingletonComponent::class)
abstract class SettingsDataBindingModule {
    @Binds
    abstract fun bindUserSettingsRepository(
        userSettingsRepositoryImpl: UserSettingsRepositoryImpl
    ): UserSettingsRepository
}