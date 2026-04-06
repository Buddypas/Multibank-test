package me.inflowsolutions.multibank

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import me.inflowsolutions.multibank.domain.UserSettingsRepository
import javax.inject.Inject

enum class ThemePreference {
    Dark,
    Light,
    System,
}

@HiltViewModel
class MainViewModel @Inject constructor(
    userSettingsRepository: UserSettingsRepository,
) : ViewModel() {
    internal val themePreferenceFlow = userSettingsRepository.observeThemePreference()
}