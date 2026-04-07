package me.inflowsolutions.multibank.kotlin

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class ObservableCache<K, V>(initial: Map<K, V> = emptyMap()) {
    private val store = MutableStateFlow(initial)

    fun observeAll(): Flow<Map<K, V>> = store.asStateFlow()

    fun observe(key: K): Flow<V?> = store.map { it[key] }

    fun get(key: K): V? = store.value[key]

    fun update(key: K, block: (V) -> V) {
        store.update { map ->
            val existing = map[key] ?: return@update map
            map + (key to block(existing))
        }
    }
}
