package me.inflowsolutions.multibank.ui.screens.detail

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.SavedStateHandle
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import me.inflowsolutions.multibank.stocks.domain.StockRepository
import me.inflowsolutions.multibank.stocks.domain.model.Stock
import me.inflowsolutions.multibank.stocks.presentation.model.StockUiModel
import me.inflowsolutions.multibank.ui.screens.detail.DetailContract.UiState
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {
    private val testDispatcher = UnconfinedTestDispatcher()
    private val stockFlow = MutableSharedFlow<Stock?>()

    private val stockRepository = mockk<StockRepository> {
        every { observeStock(any()) } returns stockFlow
    }

    private val uiMapper = mockk<DetailUiMapper>()
    private val savedStateHandle = SavedStateHandle(mapOf("symbol" to "AAPL"))

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createSut() = DetailViewModel(savedStateHandle, stockRepository, uiMapper)

    @Test
    fun `given VM created, when no stock emitted, then state is Loading`() {
        val viewModel = createSut()
        assertTrue(viewModel.state.value is UiState.Loading)
    }

    @Test
    fun `given VM created, when stock emitted, then state is Content with mapped data`() = runTest {
        val stock = Stock(
            symbol = "AAPL",
            name = "Apple Inc.",
            description = "Tech company",
            latestPrice = 150.0,
            priceHistory = listOf(145.0, 148.0),
        )
        val stockUiModel = StockUiModel(
            symbol = "AAPL",
            name = "Apple Inc.",
            formattedPrice = "$150.00",
            changeValue = 2.0,
            changePercent = "+1.35%",
            iconColor = Color.Blue,
        )
        val expectedState = UiState.Content(
            stock = stockUiModel,
            description = "Tech company",
            open = "$145.00",
            high = "$150.00",
            low = "$145.00",
        )
        every { uiMapper(stock) } returns expectedState

        val viewModel = createSut()
        stockFlow.emit(stock)

        assertEquals(expectedState, viewModel.state.value)
    }

    @Test
    fun `given VM created, when null stock emitted, then state remains Loading`() = runTest {
        val viewModel = createSut()
        stockFlow.emit(null)

        assertTrue(viewModel.state.value is UiState.Loading)
    }

    @Test
    fun `given VM created, when multiple stocks emitted, then state reflects latest`() = runTest {
        val stock1 = Stock(
            symbol = "AAPL",
            name = "Apple Inc.",
            description = "Tech company",
            latestPrice = 150.0,
            priceHistory = listOf(148.0),
        )
        val stock2 = Stock(
            symbol = "AAPL",
            name = "Apple Inc.",
            description = "Tech company",
            latestPrice = 155.0,
            priceHistory = listOf(148.0, 150.0),
        )
        val state1 = UiState.Content(
            stock = StockUiModel("AAPL", "Apple Inc.", "$150.00", 2.0, "+1.35%", Color.Blue),
            description = "Tech company",
            open = "$148.00",
            high = "$150.00",
            low = "$148.00",
        )
        val state2 = UiState.Content(
            stock = StockUiModel("AAPL", "Apple Inc.", "$155.00", 5.0, "+3.33%", Color.Blue),
            description = "Tech company",
            open = "$148.00",
            high = "$155.00",
            low = "$148.00",
        )

        every { uiMapper(stock1) } returns state1
        every { uiMapper(stock2) } returns state2

        val viewModel = createSut()
        stockFlow.emit(stock1)
        stockFlow.emit(stock2)

        assertEquals(state2, viewModel.state.value)
    }
}
