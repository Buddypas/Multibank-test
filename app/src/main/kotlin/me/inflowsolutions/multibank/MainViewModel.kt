package me.inflowsolutions.multibank

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import me.inflowsolutions.multibank.settings.domain.UserSettingsRepository
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    userSettingsRepository: UserSettingsRepository,
) : ViewModel() {
    internal val themePreferenceFlow = userSettingsRepository.observeThemePreference()
}