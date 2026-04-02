package me.inflowsolutions.multibank.ui.screen.feed

object FeedContract {
    data class StockUiModel(
        val symbol: String,
        val name: String,
    )

    data class UiState(
        val stocks: List<StockUiModel> = emptyList(),
        val isLoading: Boolean = true,
    )

    sealed interface UiEvent

    sealed interface UiEffect
}