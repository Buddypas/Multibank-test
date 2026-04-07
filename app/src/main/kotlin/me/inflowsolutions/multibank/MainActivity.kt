package me.inflowsolutions.multibank

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import me.inflowsolutions.multibank.domain.UserSettingsRepository
import me.inflowsolutions.multibank.ui.navigation.MultiBankNavGraph
import me.inflowsolutions.multibank.ui.theme.MultiBankTheme
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private var navController: NavHostController? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ThemeProvider {
                val navController = rememberNavController().also { this.navController = it }
                MultiBankNavGraph(navController = navController)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        navController?.handleDeepLink(intent)
    }
}

@Composable
private fun ThemeProvider(
    viewModel: MainViewModel = hiltViewModel(),
    content: @Composable () -> Unit
) {
    val themePreference by viewModel.themePreferenceFlow.collectAsStateWithLifecycle(initialValue = ThemePreference.System)
    val isSystemInDarkTheme = isSystemInDarkTheme()
//    val userThemePreference by settingsRepository.observeThemePreference().collectAsState(initial = isSystemInDarkTheme)
//
//    LaunchedEffect(Unit) {
//        // Initialize theme preference with system theme if not set
//        if (!settingsRepository.hasUserSetThemePreference()) {
//            settingsRepository.setDarkThemeEnabled(isSystemInDarkTheme)
//        }
//    }
    val shouldSetDarkTheme = when (themePreference) {
        ThemePreference.System -> isSystemInDarkTheme
        ThemePreference.Dark -> true
        ThemePreference.Light -> false
    }

    MultiBankTheme(darkTheme = shouldSetDarkTheme) {
        content()
    }
}