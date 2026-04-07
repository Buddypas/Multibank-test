package me.inflowsolutions.multibank.ui.screens.detail

import me.inflowsolutions.multibank.stocks.presentation.model.StockUiModel

object DetailContract {
    sealed interface UiState {
        data object Loading : UiState
        data object Error : UiState
        data class Content(
            val stock: StockUiModel,
            val description: String,
            val open: String?,
            val high: String?,
            val low: String?,
        ) : UiState
    }

    sealed interface UiEvent

    sealed interface UiEffect
}
