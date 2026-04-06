package me.inflowsolutions.multibank.preferences.data

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import me.inflowsolutions.multibank.preferences.domain.KeyValueStorage
import javax.inject.Inject
import kotlin.also

class KeyValueStorageImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : KeyValueStorage {
    val storage by lazy { context.dataStore.data }

    override fun observeString(key: String, defaultValue: String?): Flow<String?> {
        return storage.map { preferences ->
            preferences[stringPreferencesKey(key)] ?: defaultValue
        }
    }

    override fun observeBoolean(key: String, defaultValue: Boolean?): Flow<Boolean?> {
        return storage.map { preferences ->
            preferences[booleanPreferencesKey(key)] ?: defaultValue
        }
    }

    override suspend fun putString(key: String, block: (String?) -> String) {
        update { preferences ->
            val currentValue = preferences[stringPreferencesKey(key)]
            preferences[stringPreferencesKey(key)] = block(currentValue)
        }
    }

    override suspend fun putBoolean(key: String, block: (Boolean?) -> Boolean) {
        update { preferences ->
            val currentValue = preferences[booleanPreferencesKey(key)]
            preferences[booleanPreferencesKey(key)] = block(currentValue)
        }
    }

    override suspend fun removeBoolean(key: String) {
        update {
            it.remove(booleanPreferencesKey(key))
        }
    }

    override suspend fun removeString(key: String) {
        update {
            it.remove(stringPreferencesKey(key))
        }
    }

    override suspend fun clear() {
        update { it.clear() }
    }

    private suspend fun <T> update(block: (MutablePreferences) -> T) {
        context.dataStore.updateData {
            it.toMutablePreferences().also { preferences ->
                block(preferences)
            }
        }
    }
}