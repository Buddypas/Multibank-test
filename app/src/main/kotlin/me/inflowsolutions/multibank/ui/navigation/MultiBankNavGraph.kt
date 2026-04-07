package me.inflowsolutions.multibank.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import kotlinx.serialization.Serializable
import me.inflowsolutions.multibank.ui.screens.detail.DetailScreen
import me.inflowsolutions.multibank.ui.screens.feed.FeedScreen

sealed interface Route {
    @Serializable
    data object Feed : Route

    @Serializable
    data class Detail(val symbol: String) : Route
}

@Composable
fun MultiBankNavGraph(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = Route.Feed,
        modifier = modifier
    ) {
        composable<Route.Feed> {
            FeedScreen(
                onSymbolClick = { itemId ->
                    navController.navigate(Route.Detail(itemId))
                },
            )
        }
        composable<Route.Detail>(
            deepLinks = listOf(
                navDeepLink<Route.Detail>(basePath = "stocks://symbol")
            )
        ) {
            DetailScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
