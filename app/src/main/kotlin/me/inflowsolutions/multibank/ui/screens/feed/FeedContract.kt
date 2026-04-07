package me.inflowsolutions.multibank.ui.screens.feed

import me.inflowsolutions.multibank.settings.domain.model.ThemePreference
import me.inflowsolutions.multibank.stocks.presentation.model.StockUiModel

object FeedContract {
    data class UiState(
        val stocks: List<StockUiModel> = emptyList(),
        val isLoading: Boolean = true,
        val isConnected: Boolean = false,
        val themePreference: ThemePreference = ThemePreference.System,
    )

    sealed interface UiEvent {
        data object ToggleConnect: UiEvent
        data class SelectTheme(val themePreference: ThemePreference) : UiEvent
    }

    sealed interface UiEffect
}