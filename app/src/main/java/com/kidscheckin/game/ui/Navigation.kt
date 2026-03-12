package com.kidscheckin.game.ui

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kidscheckin.game.ui.screens.HomeScreen
import com.kidscheckin.game.ui.screens.RecordsScreen
import com.kidscheckin.game.ui.screens.StatsScreen
import com.kidscheckin.game.ui.viewmodel.CheckInViewModel

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Records : Screen("records")
    object Stats : Screen("stats")
}

@Composable
fun KidsCheckInNavHost() {
    val navController = rememberNavController()
    val viewModel: CheckInViewModel = hiltViewModel()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onNavigateToRecords = {
                    navController.navigate(Screen.Records.route)
                },
                onNavigateToStats = {
                    navController.navigate(Screen.Stats.route)
                }
            )
        }

        composable(Screen.Records.route) {
            RecordsScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Stats.route) {
            StatsScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
