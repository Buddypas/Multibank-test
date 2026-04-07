package me.inflowsolutions.multibank.preferences.data

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import me.inflowsolutions.multibank.preferences.domain.KeyValueStorage
import javax.inject.Singleton

val Context.dataStore by preferencesDataStore(name = "settings")


@Module
@InstallIn(SingletonComponent::class)
abstract class DataStoreModule {
    @Binds
    @Singleton
    abstract fun bindsKeyValueStorage(
        keyValueStorageImpl: KeyValueStorageImpl
    ): KeyValueStorage
}