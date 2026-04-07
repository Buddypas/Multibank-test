package me.inflowsolutions.multibank.ui.screens.feed

import androidx.compose.animation.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import me.inflowsolutions.multibank.stocks.presentation.model.StockUiModel
import me.inflowsolutions.multibank.ui.screens.feed.components.ThemePreferencesSheet
import me.inflowsolutions.multibank.ui.theme.extendedColors

@Composable
fun FeedScreen(
    onSymbolClick: (String) -> Unit,
) {
    val viewModel = hiltViewModel<FeedViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showThemeSheet by remember { mutableStateOf(false) }

    if (showThemeSheet) {
        ThemePreferencesSheet(
            onSelectTheme = { viewModel.emitEvent(FeedContract.UiEvent.SelectTheme(it)) },
            currentThemePreference = state.themePreference,
            onDismiss = { showThemeSheet = false },
        )
    }

    Scaffold(
        topBar = {
            TopBar(
                isConnected = state.isConnected,
                onToggle = { viewModel.emitEvent(FeedContract.UiEvent.ToggleConnect) },
                onOpenThemeSheet = { showThemeSheet = true },
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        val listState = rememberLazyListState()

        LazyColumn(
            state = listState,
            contentPadding = innerPadding,
            modifier = Modifier.fillMaxSize(),
        ) {
            items(state.stocks, key = { it.symbol }) { stock ->
                StockView(
                    stock = stock,
                    onClick = { onSymbolClick(stock.symbol) },
                    modifier = Modifier.animateItem(),
                )
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    thickness = 0.5.dp,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopBar(
    isConnected: Boolean,
    onToggle: () -> Unit,
    onOpenThemeSheet: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "MultiBank",
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f),
        )

        IconButton(onClick = onOpenThemeSheet) {
            Icon(
                imageVector = Icons.Outlined.Contrast,
                contentDescription = "Theme",
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }

        Spacer(Modifier.width(4.dp))

        val text = if (isConnected) "Stop" else "Start"
        val bgColor = if (isConnected) MaterialTheme.extendedColors.negative else MaterialTheme.extendedColors.positive

        OutlinedButton(
            onClick = onToggle,
            colors = ButtonDefaults.outlinedButtonColors(containerColor = bgColor),
            modifier = Modifier.widthIn(min = 88.dp),
        ) {
            Text(
                text = text,
                color = if (isConnected) MaterialTheme.extendedColors.onNegative else MaterialTheme.extendedColors.onPositive,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun StockView(
    stock: StockUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StockTitleView(stock, Modifier.weight(1f))
        StockValueView(stock)
    }
}

@Composable
private fun StockValueView(stock: StockUiModel) {
    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.Center) {
        StockPriceView(stock.formattedPrice, stock.changeValue)

        stock.changePercent?.let { changePercent ->
            Spacer(Modifier.height(4.dp))

            val (badgeBg, badgeFg) = when {
                stock.changeValue > 0 -> MaterialTheme.extendedColors.positive to MaterialTheme.extendedColors.onPositive
                stock.changeValue < 0 -> MaterialTheme.extendedColors.negative to MaterialTheme.extendedColors.onNegative
                else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = badgeBg,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    when {
                        stock.changeValue > 0 -> Text("▲", color = badgeFg, style = MaterialTheme.typography.labelSmall)
                        stock.changeValue < 0 -> Text("▼", color = badgeFg, style = MaterialTheme.typography.labelSmall)
                    }
                    Text(
                        text = changePercent,
                        color = badgeFg,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun StockPriceView(formattedPrice: String, changeValue: Double) {
    val defaultTextColor = MaterialTheme.colorScheme.onBackground
    val positiveColor = MaterialTheme.extendedColors.positive
    val negativeColor = MaterialTheme.extendedColors.negative
    val animatedTextColor = remember(defaultTextColor) { Animatable(defaultTextColor) }
    var isInitialComposition by remember { mutableStateOf(true) }

    LaunchedEffect(changeValue) {
        if (isInitialComposition) {
            isInitialComposition = false
            return@LaunchedEffect
        }

        val targetColor = when {
            changeValue > 0 -> positiveColor
            changeValue < 0 -> negativeColor
            else -> defaultTextColor
        }

        if (targetColor != defaultTextColor) {
            animatedTextColor.snapTo(targetColor)     // instantly set the color
            delay(1500L)                       // hold for 1 second
            animatedTextColor.animateTo(defaultTextColor)   // smoothly revert
        } else {
            animatedTextColor.snapTo(defaultTextColor)
        }
    }

    Text(
        text = formattedPrice,
        color = animatedTextColor.value,
        style = MaterialTheme.typography.titleSmall,
    )
}

@Composable
private fun StockTitleView(stock: StockUiModel, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        StockAvatar(stock.iconColor)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = stock.symbol,
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stock.name,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun StockAvatar(iconColor: Color) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(iconColor),
        contentAlignment = Alignment.Center,
    ) {}
}
