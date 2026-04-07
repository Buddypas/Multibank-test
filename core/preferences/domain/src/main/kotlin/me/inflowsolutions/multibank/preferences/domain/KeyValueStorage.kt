package me.inflowsolutions.multibank.preferences.domain

import kotlinx.coroutines.flow.Flow

interface KeyValueStorage {
    fun observeString(key: String, defaultValue: String? = null): Flow<String?>
    fun observeBoolean(key: String, defaultValue: Boolean? = null): Flow<Boolean?>

    suspend fun putString(key: String, block: (String?) -> String)
    suspend fun putBoolean(key: String, block: (Boolean?) -> Boolean)

    suspend fun removeString(key: String)
    suspend fun removeBoolean(key: String)

    suspend fun clear()
}