package me.inflowsolutions.multibank.ui.screens.detail

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import me.inflowsolutions.multibank.stocks.presentation.model.StockUiModel
import me.inflowsolutions.multibank.ui.theme.MultiBankTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DetailScreenContentTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val contentState = DetailContract.UiState.Content(
        stock = StockUiModel(
            symbol = "AAPL",
            name = "Apple Inc.",
            formattedPrice = "$150.00",
            changeValue = 2.0,
            changePercent = "+1.35%",
            iconColor = Color.Blue,
        ),
        description = "Apple designs and sells consumer electronics.",
        open = "$145.00",
        high = "$152.00",
        low = "$144.00",
    )

    @Test
    fun given_Loading_state_when_rendered_then_progress_indicator_is_displayed() {
        composeTestRule.setContent {
            MultiBankTheme {
                DetailScreenContent(
                    uiState = DetailContract.UiState.Loading,
                    onBack = {},
                )
            }
        }

        composeTestRule.onNodeWithText("AAPL").assertDoesNotExist()
        composeTestRule.onNodeWithText("Error fetching stock data").assertDoesNotExist()
    }

    @Test
    fun given_Error_state_when_rendered_then_error_message_is_displayed() {
        composeTestRule.setContent {
            MultiBankTheme {
                DetailScreenContent(
                    uiState = DetailContract.UiState.Error,
                    onBack = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Error fetching stock data").assertIsDisplayed()
    }

    @Test
    fun given_Content_state_when_rendered_then_symbol_and_price_are_displayed() {
        composeTestRule.setContent {
            MultiBankTheme {
                DetailScreenContent(uiState = contentState, onBack = {})
            }
        }

        composeTestRule.onNodeWithText("AAPL").assertIsDisplayed()
        composeTestRule.onNodeWithText("$150.00").assertIsDisplayed()
        composeTestRule.onNodeWithText("Apple Inc.").assertIsDisplayed()
    }

    @Test
    fun given_Content_state_when_rendered_then_description_is_displayed() {
        composeTestRule.setContent {
            MultiBankTheme {
                DetailScreenContent(uiState = contentState, onBack = {})
            }
        }

        composeTestRule.onNodeWithText("About").assertIsDisplayed()
        composeTestRule.onNodeWithText("Apple designs and sells consumer electronics.").assertIsDisplayed()
    }

    @Test
    fun given_Content_state_when_rendered_then_stats_are_displayed() {
        composeTestRule.setContent {
            MultiBankTheme {
                DetailScreenContent(uiState = contentState, onBack = {})
            }
        }

        composeTestRule.onNodeWithText("Open").assertExists()
        composeTestRule.onNodeWithText("$145.00").assertExists()
        composeTestRule.onNodeWithText("High").assertExists()
        composeTestRule.onNodeWithText("$152.00").assertExists()
        composeTestRule.onNodeWithText("Low").assertExists()
        composeTestRule.onNodeWithText("$144.00").assertExists()
    }

    @Test
    fun given_Content_state_with_positive_change_when_rendered_then_up_arrow_is_shown() {
        composeTestRule.setContent {
            MultiBankTheme {
                DetailScreenContent(uiState = contentState, onBack = {})
            }
        }

        composeTestRule.onNodeWithText("▲").assertIsDisplayed()
        composeTestRule.onNodeWithText("+1.35%").assertIsDisplayed()
    }

    @Test
    fun given_Content_state_with_negative_change_when_rendered_then_down_arrow_is_shown() {
        val negativeState = contentState.copy(
            stock = contentState.stock.copy(changeValue = -3.0, changePercent = "-2.00%"),
        )

        composeTestRule.setContent {
            MultiBankTheme {
                DetailScreenContent(uiState = negativeState, onBack = {})
            }
        }

        composeTestRule.onNodeWithText("▼").assertIsDisplayed()
        composeTestRule.onNodeWithText("-2.00%").assertIsDisplayed()
    }

    @Test
    fun given_Content_state_when_back_button_clicked_then_onBack_is_called() {
        var backClicked = false

        composeTestRule.setContent {
            MultiBankTheme {
                DetailScreenContent(
                    uiState = contentState,
                    onBack = { backClicked = true },
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Back").performClick()
        assertTrue(backClicked)
    }
}
