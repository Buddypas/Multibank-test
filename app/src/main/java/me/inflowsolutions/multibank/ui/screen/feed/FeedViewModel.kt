package me.inflowsolutions.multibank.ui.screen.feed

import dagger.hilt.android.lifecycle.HiltViewModel
import me.inflowsolutions.multibank.domain.StockRepository
import me.inflowsolutions.multibank.shared.mvi.MviViewModel
import me.inflowsolutions.multibank.ui.screen.feed.FeedContract.UiEffect
import me.inflowsolutions.multibank.ui.screen.feed.FeedContract.UiEvent
import me.inflowsolutions.multibank.ui.screen.feed.FeedContract.UiState
import javax.inject.Inject

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val stockRepository: StockRepository,
) : MviViewModel<UiState, UiEvent, UiEffect>(UiState()) {

    init {
        val stocks = stockRepository.getStocks().map { stock ->
            FeedContract.StockUiModel(symbol = stock.symbol, name = stock.name)
        }
        updateState { copy(stocks = stocks, isLoading = false) }
    }

    override fun onEvent(event: UiEvent) {
    }
}