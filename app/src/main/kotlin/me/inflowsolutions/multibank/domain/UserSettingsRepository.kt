package me.inflowsolutions.multibank.domain

import kotlinx.coroutines.flow.Flow
import me.inflowsolutions.multibank.ThemePreference

interface UserSettingsRepository {
    suspend fun toggleThemePreference(themePreference: ThemePreference)
    fun observeThemePreference(): Flow<ThemePreference>
}