package com.antibrainrot.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.ui.browser.BrowserScreen
import com.antibrainrot.app.ui.browser.BrowserViewModel
import com.antibrainrot.app.ui.dashboard.DashboardScreen
import com.antibrainrot.app.ui.dashboard.DashboardViewModel
import com.antibrainrot.app.ui.focus.FocusScreen
import com.antibrainrot.app.ui.focus.FocusViewModel
import com.antibrainrot.app.ui.navigation.Screen
import com.antibrainrot.app.ui.permissions.PermissionsScreen
import com.antibrainrot.app.ui.settings.SettingsScreen
import com.antibrainrot.app.ui.settings.SettingsViewModel
import com.antibrainrot.app.ui.statistics.StatisticsScreen
import com.antibrainrot.app.ui.statistics.StatisticsViewModel
import com.antibrainrot.app.ui.theme.AntiBrainrotTheme

class MainActivity : ComponentActivity() {

    companion object {
        const val EXTRA_OPEN_PLATFORM = "extra_open_platform"
        const val EXTRA_OPEN_URL = "extra_open_url"
    }

    private val openPlatformState = mutableStateOf<Triple<String, String?, Long>?>(null)

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        val platform = intent?.getStringExtra(EXTRA_OPEN_PLATFORM)
        val url = intent?.getStringExtra(EXTRA_OPEN_URL)
        android.util.Log.d("MainActivity", "onNewIntent: platform=$platform, hasUrl=${!url.isNullOrBlank()}")
        if (!platform.isNullOrBlank()) {
            openPlatformState.value = Triple(platform, url, System.currentTimeMillis())
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as AntiBrainrotApp
        val targetPlatformFromIntent = intent.getStringExtra(EXTRA_OPEN_PLATFORM)
        val targetUrlFromIntent = intent.getStringExtra(EXTRA_OPEN_URL)
        if (!targetPlatformFromIntent.isNullOrBlank()) {
            openPlatformState.value = Triple(targetPlatformFromIntent, targetUrlFromIntent, System.currentTimeMillis())
        }

        setContent {
            AntiBrainrotTheme(darkTheme = true) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navTarget by openPlatformState
                    AppNavigation(
                        app = app,
                        navTarget = navTarget
                    )
                }
            }
        }
    }
}

@Composable
fun AppNavigation(
    app: AntiBrainrotApp,
    navTarget: Triple<String, String?, Long>? = null
) {
    val navController = rememberNavController()

    LaunchedEffect(navTarget) {
        val target = navTarget ?: return@LaunchedEffect
        android.util.Log.d("MainActivity", "Navigating to browser for platform=${target.first}, hasUrl=${!target.second.isNullOrBlank()}")
        navController.navigate(Screen.Browser.createRoute(target.first, target.second)) {
            popUpTo(Screen.Dashboard.route) { inclusive = false }
            launchSingleTop = false
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route
    ) {
        // Dashboard
        composable(Screen.Dashboard.route) {
            val dashboardViewModel = remember {
                DashboardViewModel(
                    platformRepository = app.platformRepository,
                    usageRepository = app.usageRepository,
                    focusRepository = app.focusRepository,
                    preferencesRepository = app.preferencesRepository
                )
            }
            DashboardScreen(
                viewModel = dashboardViewModel,
                onNavigateToBrowser = { platformId ->
                    navController.navigate(Screen.Browser.createRoute(platformId.id))
                },
                onNavigateToFocus = { navController.navigate(Screen.Focus.route) },
                onNavigateToStatistics = { navController.navigate(Screen.Statistics.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onNavigateToPermissions = { navController.navigate(Screen.PermissionsSetup.route) }
            )
        }

        // Browser
        composable(
            route = Screen.Browser.route,
            arguments = listOf(
                navArgument("platformId") { type = NavType.StringType },
                navArgument("url") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val platformIdStr = backStackEntry.arguments?.getString("platformId") ?: PlatformId.YOUTUBE.id
            val platformId = PlatformId.fromId(platformIdStr) ?: PlatformId.YOUTUBE
            val targetUrl = backStackEntry.arguments?.getString("url")

            val browserViewModel = remember(platformId, targetUrl) {
                BrowserViewModel(
                    platformId = platformId,
                    initialUrl = if (targetUrl.isNullOrBlank()) null else targetUrl,
                    platformRepository = app.platformRepository,
                    filterRuleRepository = app.filterRuleRepository,
                    usageRepository = app.usageRepository,
                    preferencesRepository = app.preferencesRepository
                )
            }

            BrowserScreen(
                viewModel = browserViewModel,
                filterEngine = app.filterEngine,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Focus
        composable(Screen.Focus.route) {
            val focusViewModel = remember {
                FocusViewModel(
                    focusRepository = app.focusRepository,
                    preferencesRepository = app.preferencesRepository
                )
            }
            FocusScreen(
                viewModel = focusViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Statistics
        composable(Screen.Statistics.route) {
            val statisticsViewModel = remember {
                StatisticsViewModel(
                    usageRepository = app.usageRepository
                )
            }
            StatisticsScreen(
                viewModel = statisticsViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Settings
        composable(Screen.Settings.route) {
            val settingsViewModel = remember {
                SettingsViewModel(
                    platformRepository = app.platformRepository,
                    preferencesRepository = app.preferencesRepository,
                    usageRepository = app.usageRepository
                )
            }
            SettingsScreen(
                viewModel = settingsViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToPermissions = { navController.navigate(Screen.PermissionsSetup.route) }
            )
        }

        // Permissions Setup
        composable(Screen.PermissionsSetup.route) {
            PermissionsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
