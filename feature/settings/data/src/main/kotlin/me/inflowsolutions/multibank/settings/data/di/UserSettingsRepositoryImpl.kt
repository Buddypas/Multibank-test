package me.inflowsolutions.multibank.settings.data.di

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import me.inflowsolutions.multibank.preferences.domain.KeyValueStorage
import me.inflowsolutions.multibank.settings.domain.UserSettingsRepository
import me.inflowsolutions.multibank.settings.domain.model.ThemePreference
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserSettingsRepositoryImpl @Inject constructor(
    private val keyValueStorage: KeyValueStorage,
) : UserSettingsRepository {
    override suspend fun toggleThemePreference(themePreference: ThemePreference) {
        when (themePreference) {
            ThemePreference.Dark -> keyValueStorage.putBoolean(IsDarkThemeKey) { true }
            ThemePreference.Light -> keyValueStorage.putBoolean(IsDarkThemeKey) { false }
            ThemePreference.System -> keyValueStorage.removeBoolean(IsDarkThemeKey)
        }
    }

    override fun observeThemePreference(): Flow<ThemePreference> {
        return keyValueStorage.observeBoolean(IsDarkThemeKey, null)
            .map {
                when (it) {
                    true -> ThemePreference.Dark
                    false -> ThemePreference.Light
                    null -> ThemePreference.System
                }
            }
    }

    private companion object {
        const val IsDarkThemeKey = "is_dark_theme_key"
    }
}