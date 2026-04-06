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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.inflowsolutions.multibank.ui.icons.ArrowBack
import me.inflowsolutions.multibank.ui.theme.Green

private val stockDescriptions = mapOf(
    "AAPL" to "Apple Inc. designs, manufactures, and markets smartphones, personal computers, tablets, wearables, and accessories worldwide.",
    "MSFT" to "Microsoft Corporation develops and supports software, services, devices, and solutions worldwide.",
    "GOOGL" to "Alphabet Inc. offers various products and platforms in the United States, Europe, the Middle East, Africa, the Asia-Pacific, Canada, and Latin America.",
    "AMZN" to "Amazon.com Inc. engages in the retail sale of consumer products, advertising, and subscription services through online and physical stores.",
    "NVDA" to "NVIDIA Corporation designs and manufactures graphics processing units and system-on-chip units for gaming, data centers, and autonomous vehicles.",
    "META" to "Meta Platforms Inc. engages in the development of products that enable people to connect and share through mobile devices, PCs, and other surfaces.",
    "TSLA" to "Tesla Inc. designs, develops, manufactures, leases, and sells electric vehicles, energy generation, and storage systems.",
    "BRK.B" to "Berkshire Hathaway Inc. engages in insurance, freight rail transportation, and utility businesses through its subsidiaries.",
    "JPM" to "JPMorgan Chase & Co. operates as a financial services company worldwide, offering investment banking and financial transaction processing.",
    "V" to "Visa Inc. operates as a payments technology company worldwide, facilitating digital payments among consumers and businesses.",
)

@Composable
fun DetailScreen(symbol: String, onBack: () -> Unit) {
    val description = remember(symbol) {
        stockDescriptions[symbol] ?: "A publicly traded company listed on major stock exchanges."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Top Bar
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
                text = symbol,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleLarge,
            )
        }

        // Scrollable content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            // Price section
            PriceSection(symbol)

            // Chart placeholder
            ChartPlaceholder()

            // About card
            AboutCard(description)

            // Stats card
            StatsCard()
        }
    }
}

@Composable
private fun PriceSection(symbol: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val companyName = stockDescriptions.keys
            .find { it == symbol }
            ?.let { "$symbol Corporation" }
            ?: symbol
        Text(
            text = companyName,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "$247.83",
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.headlineLarge,
        )
        Spacer(Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Green,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("▲", color = Color.White, fontSize = 12.sp)
                    Text(
                        text = "+3.42%",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
            }
            Text(
                text = "+\$8.19 today",
                color = Green,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun ChartPlaceholder() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column {
            // Bar chart area
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom,
            ) {
                val heights = listOf(60, 72, 55, 80, 68, 90, 75, 95, 82, 100, 88, 110, 92, 105, 98, 115, 108, 120, 105, 125)
                heights.forEach { h ->
                    Box(
                        modifier = Modifier
                            .width(8.dp)
                            .height((h * 0.9).dp)
                            .background(
                                Green.copy(alpha = 0.7f),
                                RoundedCornerShape(2.dp),
                            )
                    )
                }
            }
            // Time period selectors
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                listOf("1D", "1W", "1M", "3M", "1Y", "ALL").forEach { label ->
                    Text(
                        text = label,
                        color = if (label == "1D") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall,
                    )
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
private fun StatsCard() {
    val stats = listOf(
        "Open" to "$240.15",
        "High" to "$252.30",
        "Low" to "$238.40",
        "Volume" to "42.3M",
        "Mkt Cap" to "$3.07T",
        "P/E Ratio" to "68.4",
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            for (i in stats.indices step 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    for (j in 0..1) {
                        if (i + j < stats.size) {
                            val (label, value) = stats[i + j]
                            Row(
                                modifier = Modifier.weight(1f),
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
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
