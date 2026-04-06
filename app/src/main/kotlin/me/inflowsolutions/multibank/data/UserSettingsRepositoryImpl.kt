package me.inflowsolutions.multibank.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import me.inflowsolutions.multibank.ThemePreference
import me.inflowsolutions.multibank.domain.UserSettingsRepository
import me.inflowsolutions.multibank.preferences.domain.KeyValueStorage
import timber.log.Timber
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
                Timber.d("0--> theme pref $it")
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