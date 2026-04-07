package me.inflowsolutions.multibank.ui.screens.feed

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import me.inflowsolutions.multibank.domain.StockRepository
import me.inflowsolutions.multibank.domain.UserSettingsRepository
import me.inflowsolutions.multibank.kotlin.combineTuple
import me.inflowsolutions.multibank.mvi.MviViewModel
import me.inflowsolutions.multibank.ui.common.CommonStockUiMapper
import me.inflowsolutions.multibank.ui.screens.feed.FeedContract.UiEffect
import me.inflowsolutions.multibank.ui.screens.feed.FeedContract.UiEvent
import me.inflowsolutions.multibank.ui.screens.feed.FeedContract.UiState
import javax.inject.Inject

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val stockRepository: StockRepository,
    private val uiMapper: CommonStockUiMapper,
    private val userSettingsRepository: UserSettingsRepository,
) : MviViewModel<UiState, UiEvent, UiEffect>(UiState()) {
    init {
        stockRepository.observeStocks()
            .map { stocks ->
                stocks.map { uiMapper(it) }
            }.onEach {
                updateState { copy(stocks = it, isLoading = false) }
            }.launchIn(viewModelScope)

        userSettingsRepository.observeThemePreference()
            .onEach { updateState { copy(themePreference = it) } }
            .launchIn(viewModelScope)

        stockRepository.observeIsConnected()
            .onEach { connected -> updateState { copy(isConnected = connected) } }
            .launchIn(viewModelScope)
    }

    override fun handleEvent(event: UiEvent) {
        when (event) {
            UiEvent.ToggleConnect -> {
                if (state.value.isConnected) {
                    stockRepository.stopObservingStocks()
                } else {
                    stockRepository.startObservingStocks()
                }
            }

            is UiEvent.SelectTheme -> {
                viewModelScope.launch {
                    userSettingsRepository.toggleThemePreference(event.themePreference)
                }
            }
        }
    }
}