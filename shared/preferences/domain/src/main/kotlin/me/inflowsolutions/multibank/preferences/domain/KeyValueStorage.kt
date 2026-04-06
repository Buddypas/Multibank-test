package me.inflowsolutions.multibank.preferences.domain

interface KeyValueStorage {
    fun getString(key: String, defaultValue: String? = null): String?
    fun getInt(key: String, defaultValue: Int? = null): Int?
    fun getBoolean(key: String, defaultValue: Boolean? = null): Boolean?

    fun putString(key: String, value: String)
    fun putInt(key: String, value: Int)
    fun putBoolean(key: String, value: Boolean)

    fun remove(key: String)
    fun clear()

    fun contains(key: String): Boolean
}