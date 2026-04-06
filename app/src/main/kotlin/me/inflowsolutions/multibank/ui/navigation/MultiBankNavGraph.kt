package me.inflowsolutions.multibank.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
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
        composable<Route.Detail> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.Detail>()
            val symbol = route.symbol

            DetailScreen(
                symbol = symbol,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
