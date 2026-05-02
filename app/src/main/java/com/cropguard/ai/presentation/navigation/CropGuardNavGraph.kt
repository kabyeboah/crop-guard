package com.cropguard.ai.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.compose.rememberNavController
import com.cropguard.ai.presentation.screens.history.HistoryScreen
import com.cropguard.ai.presentation.screens.home.HomeScreen
import com.cropguard.ai.presentation.screens.onboarding.OnboardingScreen
import com.cropguard.ai.presentation.screens.result.ResultScreen
import com.cropguard.ai.presentation.screens.scanner.ScannerScreen
import com.cropguard.ai.presentation.screens.settings.SettingsScreen
import com.cropguard.ai.presentation.screens.splash.SplashScreen

/**
 * Defines application navigation graph for CropGuard AI.
 * Strictly aligned with the 9-screen architecture specified in the guide.
 */
@Composable
fun CropGuardNavGraph(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = NavRoute.Splash.route
    ) {
        composable(NavRoute.Splash.route) {
            SplashScreen(navController = navController)
        }
        composable(NavRoute.Onboarding.route) {
            OnboardingScreen(navController = navController)
        }
        composable(NavRoute.Home.route) {
            HomeScreen(navController = navController)
        }
        composable(NavRoute.Scanner.route) {
            ScannerScreen(navController = navController)
        }
        composable(
            route = NavRoute.Result.routeWithArgs,
            arguments = listOf(navArgument(NavRoute.Result.ARG_SCAN_ID) { type = NavType.LongType })
        ) { backStackEntry ->
            val scanId = backStackEntry.arguments?.getLong(NavRoute.Result.ARG_SCAN_ID) ?: 0L
            ResultScreen(navController = navController, scanId = scanId)
        }
        composable(NavRoute.History.route) {
            HistoryScreen(navController = navController)
        }
        composable(NavRoute.Settings.route) {
            SettingsScreen(navController = navController)
        }
    }
}

/**
 * Navigation routes used across the app.
 */
sealed class NavRoute(val route: String) {
    data object Splash : NavRoute("splash")
    data object Onboarding : NavRoute("onboarding")
    data object Home : NavRoute("home")
    data object Scanner : NavRoute("scanner")
    data object Result : NavRoute("result/{scanId}") {
        const val ARG_SCAN_ID: String = "scanId"
        val routeWithArgs: String = "result/{$ARG_SCAN_ID}"

        /**
         * Creates a concrete route including the given scan identifier.
         */
        fun createRoute(scanId: Long): String = "result/$scanId"
    }

    data object History : NavRoute("history")
    data object Settings : NavRoute("settings")
}

