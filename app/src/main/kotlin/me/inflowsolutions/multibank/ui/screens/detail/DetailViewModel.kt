package me.inflowsolutions.multibank.ui.screens.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import me.inflowsolutions.multibank.domain.StockRepository
import me.inflowsolutions.multibank.mvi.MviViewModel
import me.inflowsolutions.multibank.ui.common.CommonStockUiMapper
import me.inflowsolutions.multibank.ui.navigation.Route
import me.inflowsolutions.multibank.ui.screens.detail.DetailContract.UiEffect
import me.inflowsolutions.multibank.ui.screens.detail.DetailContract.UiEvent
import me.inflowsolutions.multibank.ui.screens.detail.DetailContract.UiState
import javax.inject.Inject

// TODO: Consider adding DataState
@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    stockRepository: StockRepository,
    private val uiMapper: DetailUiMapper,
) : MviViewModel<UiState, UiEvent, UiEffect>(UiState.Loading) {

    private val symbol: String = savedStateHandle.toRoute<Route.Detail>().symbol

    init {
        stockRepository.observeStock(symbol)
            .filterNotNull()
            .map { uiMapper(it) }
            .onEach { updateState { it } }
            .launchIn(viewModelScope)
    }

    override fun handleEvent(event: UiEvent) {
        // No events — detail screen is read-only
    }
}
