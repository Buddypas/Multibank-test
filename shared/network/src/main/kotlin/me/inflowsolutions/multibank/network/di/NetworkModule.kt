package me.inflowsolutions.multibank.network.di

import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import kotlinx.coroutines.CoroutineScope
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

    @Provides
    @Singleton
    @WebSocketScope
    fun provideWebSocketScope(): CoroutineScope {
        return ProcessLifecycleOwner.get().lifecycleScope
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkBindingModule {

    @Binds
    abstract fun bindWebSocketConnection(
        analyticsServiceImpl: WebSocketConnectionImpl
    ): WebSocketConnection
}