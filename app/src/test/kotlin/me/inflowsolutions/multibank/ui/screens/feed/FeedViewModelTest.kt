package me.inflowsolutions.multibank.ui.screens.feed

import androidx.compose.ui.graphics.Color
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import me.inflowsolutions.multibank.settings.domain.UserSettingsRepository
import me.inflowsolutions.multibank.settings.domain.model.ThemePreference
import me.inflowsolutions.multibank.stocks.domain.StockRepository
import me.inflowsolutions.multibank.stocks.domain.model.Stock
import me.inflowsolutions.multibank.stocks.presentation.CommonStockUiMapper
import me.inflowsolutions.multibank.stocks.presentation.model.StockUiModel
import me.inflowsolutions.multibank.ui.screens.feed.FeedContract.UiEvent
import me.inflowsolutions.multibank.ui.screens.feed.FeedContract.UiState
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FeedViewModelTest {
    private val testDispatcher = UnconfinedTestDispatcher()
    private val stocksFlow = MutableSharedFlow<List<Stock>>()
    private val isConnectedFlow = MutableSharedFlow<Boolean>()
    private val themeFlow = MutableSharedFlow<ThemePreference>()

    private val stockRepository = mockk<StockRepository> {
        every { observeStocks() } returns stocksFlow
        every { observeIsConnected() } returns isConnectedFlow
        justRun { startObservingStocks() }
        justRun { stopObservingStocks() }
    }

    private val userSettingsRepository = mockk<UserSettingsRepository> {
        every { observeThemePreference() } returns themeFlow
        coJustRun { toggleThemePreference(any()) }
    }

    private val uiMapper = mockk<CommonStockUiMapper>()
    private fun createSut() =  FeedViewModel(stockRepository, uiMapper, userSettingsRepository)

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `given VM created, when no emissions, then state has default values`() {
        val viewModel = createSut()
        assertEquals(UiState(), viewModel.state.value)
    }

    @Test
    fun `given VM created, when stocks emitted, then state contains mapped stocks and loading is false`() = runTest {
        val viewModel = createSut()

        val stock = Stock(
            symbol = "AAPL",
            name = "Apple Inc.",
            description = "Tech company",
            latestPrice = 150.0,
            priceHistory = listOf(148.0),
        )
        val uiModel = StockUiModel(
            symbol = "AAPL",
            name = "Apple Inc.",
            formattedPrice = "$150.00",
            changeValue = 2.0,
            changePercent = "+1.35%",
            iconColor = Color.Blue,
        )
        every { uiMapper(stock) } returns uiModel

        stocksFlow.emit(listOf(stock))

        val state = viewModel.state.value
        assertEquals(listOf(uiModel), state.stocks)
        assertEquals(false, state.isLoading)
    }

    @Test
    fun `given VM created, when connection status emits true, then isConnected is true`() = runTest {
        val viewModel = createSut()
        isConnectedFlow.emit(true)
        assertEquals(true, viewModel.state.value.isConnected)
    }

    @Test
    fun `given VM created, when connection status emits false, then isConnected is false`() = runTest {
        val viewModel = createSut()
        isConnectedFlow.emit(false)
        assertEquals(false, viewModel.state.value.isConnected)
    }

    @Test
    fun `given VM created, when theme preference emits Dark, then themePreference is Dark`() = runTest {
        val viewModel = createSut()
        themeFlow.emit(ThemePreference.Dark)
        assertEquals(ThemePreference.Dark, viewModel.state.value.themePreference)
    }

    @Test
    fun `given disconnected, when ToggleConnect emitted, then startObservingStocks is called`() = runTest {
        val viewModel = createSut()
        isConnectedFlow.emit(false)
        viewModel.emitEvent(UiEvent.ToggleConnect)
        verify { stockRepository.startObservingStocks() }
    }

    @Test
    fun `given connected, when ToggleConnect emitted, then stopObservingStocks is called`() = runTest {
        val viewModel = createSut()
        isConnectedFlow.emit(true)
        viewModel.emitEvent(UiEvent.ToggleConnect)
        verify { stockRepository.stopObservingStocks() }
    }

    @Test
    fun `given VM created, when SelectTheme Light emitted, then toggleThemePreference called with Light`() = runTest {
        val viewModel = createSut()
        viewModel.emitEvent(UiEvent.SelectTheme(ThemePreference.Light))
        coVerify { userSettingsRepository.toggleThemePreference(ThemePreference.Light) }
    }
}
