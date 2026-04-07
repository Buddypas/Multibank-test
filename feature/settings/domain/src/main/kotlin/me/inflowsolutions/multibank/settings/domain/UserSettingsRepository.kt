package me.inflowsolutions.multibank.settings.domain

import kotlinx.coroutines.flow.Flow
import me.inflowsolutions.multibank.settings.domain.model.ThemePreference

interface UserSettingsRepository {
    suspend fun toggleThemePreference(themePreference: ThemePreference)
    fun observeThemePreference(): Flow<ThemePreference>
}