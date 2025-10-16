package com.jules.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.jules.app.data.ApiKeyManager
import com.jules.app.navigation.Screen
import com.jules.app.ui.detail.SessionDetailScreen
import com.jules.app.ui.session.SessionListScreen
import com.jules.app.ui.settings.SettingsScreen
import com.jules.app.ui.source.SourceSelectionScreen
import com.jules.app.ui.theme.JulesAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            JulesAppTheme {
                Surface(modifier = Modifier, color = MaterialTheme.colorScheme.background) {
                    AppNavigator()
                }
            }
        }
    }
}

@Composable
fun AppNavigator() {
    val context = LocalContext.current
    val apiKeyManager = remember { ApiKeyManager(context) }
    val navController = rememberNavController()
    val hasApiKey by remember { mutableStateOf(apiKeyManager.getApiKey()?.isNotBlank() == true) }
    val startDestination = if (hasApiKey) Screen.SourceSelection.route else Screen.Settings.route

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Settings.route) {
            SettingsScreen(onApiKeySaved = {
                navController.navigate(Screen.SourceSelection.route) {
                    popUpTo(Screen.Settings.route) { inclusive = true }
                }
            })
        }
        composable(Screen.SourceSelection.route) {
            SourceSelectionScreen(navController)
        }
        composable(
            route = Screen.SessionList.route,
            arguments = listOf(navArgument("sourceName") { type = NavType.StringType })
        ) { backStackEntry ->
            val sourceName = backStackEntry.arguments?.getString("sourceName") ?: ""
            SessionListScreen(navController, sourceName)
        }
        composable(
            route = Screen.SessionDetail.route,
            arguments = listOf(navArgument("sessionId") { type = NavType.StringType })
        ) { backStackEntry ->
            val sessionId = backStackEntry.arguments?.getString("sessionId") ?: ""
            SessionDetailScreen(navController, sessionId)
        }
    }
}