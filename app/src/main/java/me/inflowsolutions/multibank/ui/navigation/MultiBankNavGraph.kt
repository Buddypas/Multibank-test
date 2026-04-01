package me.inflowsolutions.multibank.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import me.inflowsolutions.multibank.ui.screen.DetailScreen
import me.inflowsolutions.multibank.ui.screen.ListScreen

sealed interface Route {
    @Serializable
    data object List : Route

    @Serializable
    data class Detail(val symbol: String) : Route
}

@Composable
fun MultiBankNavGraph(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = Route.List,
        modifier = modifier
    ) {
        composable<Route.List> {
            ListScreen(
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
