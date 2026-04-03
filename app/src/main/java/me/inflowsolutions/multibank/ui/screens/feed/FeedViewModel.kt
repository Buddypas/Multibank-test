package me.inflowsolutions.multibank.ui.screens.feed

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import me.inflowsolutions.multibank.domain.StockRepository
import me.inflowsolutions.multibank.shared.mvi.MviViewModel
import me.inflowsolutions.multibank.ui.common.StockUiMapper
import me.inflowsolutions.multibank.ui.screens.feed.FeedContract.UiEffect
import me.inflowsolutions.multibank.ui.screens.feed.FeedContract.UiEvent
import me.inflowsolutions.multibank.ui.screens.feed.FeedContract.UiState
import javax.inject.Inject

@HiltViewModel
class FeedViewModel @Inject constructor(
    stockRepository: StockRepository,
    private val uiMapper: StockUiMapper,
) : MviViewModel<UiState, UiEvent, UiEffect>(UiState()) {

    init {
        stockRepository.observeStocks()
            .map { stocks ->
                stocks.map { uiMapper(it) }.sortedByDescending { it.formattedPrice }
            }.onEach {
                updateState { copy(stocks = it, isLoading = false) }
            }.launchIn(viewModelScope)
    }

    override fun handleEvent(event: UiEvent) {
    }
}