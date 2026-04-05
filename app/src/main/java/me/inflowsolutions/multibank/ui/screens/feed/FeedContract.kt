package me.inflowsolutions.multibank.ui.screens.feed

import me.inflowsolutions.multibank.ui.model.StockUiModel

object FeedContract {
    data class UiState(
        val stocks: List<StockUiModel> = emptyList(),
        val isLoading: Boolean = true,
        val isConnected: Boolean = false,
    )

    sealed interface UiEvent {
        data object ToggleConnect: UiEvent
    }

    sealed interface UiEffect
}