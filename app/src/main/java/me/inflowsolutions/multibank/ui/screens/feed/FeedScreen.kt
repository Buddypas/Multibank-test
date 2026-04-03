package me.inflowsolutions.multibank.ui.screens.feed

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import me.inflowsolutions.multibank.ui.model.StockUiModel
import me.inflowsolutions.multibank.ui.theme.DarkBackground
import me.inflowsolutions.multibank.ui.theme.DarkCard
import me.inflowsolutions.multibank.ui.theme.DarkSurface
import me.inflowsolutions.multibank.ui.theme.GreenBadgeBackground
import me.inflowsolutions.multibank.ui.theme.RedBadgeBackground
import me.inflowsolutions.multibank.ui.theme.TextSecondary

@Composable
fun FeedScreen(
    onSymbolClick: (String) -> Unit,
) {
    val viewModel = hiltViewModel<FeedViewModel>()
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = { FeedTopBar() },
        containerColor = DarkBackground,
    ) { innerPadding ->
        LazyColumn(
            contentPadding = innerPadding,
            modifier = Modifier.fillMaxSize(),
        ) {
            items(state.stocks, key = { it.symbol }) { stock ->
                StockView(
                    stock = stock,
                    onClick = { onSymbolClick(stock.symbol) },
                )
                HorizontalDivider(
                    color = Color(0xFF333333),
                    thickness = 0.5.dp,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun FeedTopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(DarkSurface)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "MultiBank",
            color = Color.White,
            style = MaterialTheme.typography.titleLarge,
        )
    }
}

@Composable
private fun StockView(
    stock: StockUiModel,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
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
        Text(
            text = stock.formattedPrice,
            color = Color.White,
            style = MaterialTheme.typography.titleSmall,
        )

        stock.changePercent?.let { changePercent ->
            Spacer(Modifier.height(4.dp))
            val badgeBg = when {
                stock.changeValue > 0 -> GreenBadgeBackground
                stock.changeValue < 0 -> RedBadgeBackground
                else -> DarkCard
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
                        stock.changeValue > 0 -> Text("▲", color = Color.White, fontSize = 10.sp)
                        stock.changeValue < 0 -> Text("▼", color = Color.White, fontSize = 10.sp)
                    }
                    Text(
                        text = changePercent,
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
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
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stock.name,
                color = TextSecondary,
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
