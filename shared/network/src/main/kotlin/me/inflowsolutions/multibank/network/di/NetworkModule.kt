package me.inflowsolutions.multibank.network.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import me.inflowsolutions.multibank.network.BuildConfig
import me.inflowsolutions.multibank.network.HttpClientFactory
import me.inflowsolutions.multibank.network.websocket.WebSocketConnection
import me.inflowsolutions.multibank.network.websocket.WebSocketConnectionImpl
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideHttpClient(): HttpClient {
        return HttpClientFactory.create(isDebug = BuildConfig.DEBUG)
    }

    // TODO: Move to coroutine module
    @Singleton
    @Provides
    @AppScope
    fun provideAppScope(): CoroutineScope {
        return CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkBindingModule {

    @Binds
    @Singleton
    abstract fun bindWebSocketConnection(
        analyticsServiceImpl: WebSocketConnectionImpl
    ): WebSocketConnection
}