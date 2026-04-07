package me.inflowsolutions.multibank.ui.screens.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.inflowsolutions.multibank.stocks.presentation.model.StockUiModel
import me.inflowsolutions.multibank.ui.icons.ArrowBack
import me.inflowsolutions.multibank.ui.theme.MultiBankTheme
import me.inflowsolutions.multibank.ui.theme.extendedColors

@Composable
fun DetailScreen(
    onBack: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    DetailScreenContent(uiState = uiState, onBack = onBack)
}

@Composable
internal fun DetailScreenContent(
    uiState: DetailContract.UiState,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        TopBar(onBack, uiState)

        when (val state = uiState) {
            is DetailContract.UiState.Content -> {
                // Scrollable content
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    PriceSection(
                        companyName = state.stock.name,
                        formattedPrice = state.stock.formattedPrice,
                        changeValue = state.stock.changeValue,
                        changePercent = state.stock.changePercent,
                    )
                    AboutCard(state.description)
                    StatsCard(
                        open = state.open,
                        high = state.high,
                        low = state.low,
                    )
                }
            }

            DetailContract.UiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            DetailContract.UiState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Error fetching stock data")
                }
            }
        }
    }
}

@Composable
private fun TopBar(
    onBack: () -> Unit,
    uiState: DetailContract.UiState
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                ArrowBack,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.width(4.dp))
        Text(
            text = (uiState as? DetailContract.UiState.Content)?.stock?.symbol.orEmpty(),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleLarge,
        )
    }
}

@Composable
private fun PriceSection(
    companyName: String,
    formattedPrice: String,
    changeValue: Double,
    changePercent: String?,
) {
    val isPositive = changeValue >= 0
    val changeColor = if (isPositive) MaterialTheme.extendedColors.positive else MaterialTheme.extendedColors.negative
    val onChangeColor = if (isPositive) MaterialTheme.extendedColors.onPositive else MaterialTheme.extendedColors.onNegative
    val arrow = if (isPositive) "▲" else "▼"

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = companyName,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = formattedPrice,
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.headlineLarge,
        )
        Spacer(Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (changePercent != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = changeColor,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(arrow, color = onChangeColor, style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = changePercent,
                            color = onChangeColor,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutCard(description: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "About",
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = description,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun StatsCard(
    open: String?,
    high: String?,
    low: String?,
) {
    val stats = listOfNotNull(
        open?.let { "Open" to it },
        high?.let { "High" to it },
        low?.let { "Low" to it },
    )

    if (stats.isEmpty()) return

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            stats.forEach { (label, value) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = label,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        text = value,
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailScreenContentPreview() {
    MultiBankTheme {
        DetailScreenContent(
            uiState = DetailContract.UiState.Content(
                stock = StockUiModel(
                    symbol = "AAPL",
                    name = "Apple Inc.",
                    formattedPrice = "$253.12",
                    changeValue = 2.45,
                    changePercent = "0.98%",
                    iconColor = MaterialTheme.extendedColors.positive,
                ),
                description = "Apple Inc. designs, manufactures, and markets smartphones, personal computers, tablets, wearables, and accessories worldwide.",
                open = "$250.67",
                high = "$255.30",
                low = "$248.40",
            ),
            onBack = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailScreenLoadingPreview() {
    MultiBankTheme {
        DetailScreenContent(
            uiState = DetailContract.UiState.Loading,
            onBack = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailScreenErrorPreview() {
    MultiBankTheme {
        DetailScreenContent(
            uiState = DetailContract.UiState.Error,
            onBack = {},
        )
    }
}
