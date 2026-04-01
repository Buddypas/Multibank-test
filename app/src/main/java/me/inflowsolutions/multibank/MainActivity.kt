package me.inflowsolutions.multibank

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import me.inflowsolutions.multibank.ui.navigation.MultiBankNavGraph
import me.inflowsolutions.multibank.ui.theme.MultiBankTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MultiBankTheme {
                val navController = rememberNavController()
                MultiBankNavGraph(navController = navController)
            }
        }
    }
}
