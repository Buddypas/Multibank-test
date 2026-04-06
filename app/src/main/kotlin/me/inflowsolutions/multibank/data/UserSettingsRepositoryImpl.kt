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

    override fun toggleThemePreference(themePreference: ThemePreference) {
        TODO("Not yet implemented")
    }

    override fun observeThemePreference(): Flow<ThemePreference> {
        return keyValueStorage.observeBoolean("theme_preference_key", null)
            .map {
                Timber.d("0--> theme pref $it")
                when (it) {
                    true -> ThemePreference.Dark
                    false -> ThemePreference.Light
                    null -> ThemePreference.System
                }
            }
    }
}