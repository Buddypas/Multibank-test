package me.inflowsolutions.multibank.network.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import me.inflowsolutions.multibank.network.BuildConfig
import me.inflowsolutions.multibank.network.HttpClientFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideHttpClient(): HttpClient {
        return HttpClientFactory.create(isDebug = BuildConfig.DEBUG)
    }
}
