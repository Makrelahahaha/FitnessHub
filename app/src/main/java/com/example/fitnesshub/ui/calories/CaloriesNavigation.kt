package com.example.fitnesshub.ui.calories

import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.fitnesshub.FitnessHubApplication
import com.example.fitnesshub.data.local.DefaultUser
import com.example.fitnesshub.data.local.FitnessHubDatabase
import com.example.fitnesshub.navigation.TopLevelDestination

object CaloriesRoutes {
    const val Main = "calories/main"
    const val WaterTracker = "calories/water-tracker"
}

fun NavGraphBuilder.caloriesGraph(navController: NavHostController) {
    navigation(
        route = TopLevelDestination.Calories.route,
        startDestination = CaloriesRoutes.Main
    ) {
        composable(CaloriesRoutes.Main) {
            val context = LocalContext.current
            val appContainer = (context.applicationContext as FitnessHubApplication).container
            val userDao = FitnessHubDatabase.getInstance(context.applicationContext).userDao()
            val viewModel: CaloriesViewModel = viewModel(
                factory = CaloriesViewModel.factory(
                    calorieRepository = appContainer.calorieRepository,
                    userDao = userDao,
                    userId = DefaultUser.ID
                )
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            CaloriesScreen(
                uiState = uiState,
                onAddMeal = viewModel::addLog,
                onDeleteLog = viewModel::deleteLog,
                onNavigateToWaterTracker = {
                    navController.navigate(CaloriesRoutes.WaterTracker)
                }
            )
        }

        composable(CaloriesRoutes.WaterTracker) {
            val context = LocalContext.current
            val appContainer = (context.applicationContext as FitnessHubApplication).container
            val userDao = FitnessHubDatabase.getInstance(context.applicationContext).userDao()
            val viewModel: WaterTrackerViewModel = viewModel(
                factory = WaterTrackerViewModel.factory(
                    repository = appContainer.waterRepository,
                    userDao = userDao,
                    settingsRepository = appContainer.userSettingsRepository,
                    userId = DefaultUser.ID
                )
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            WaterTrackerScreen(
                uiState = uiState,
                onAddWater = viewModel::addWater,
                onDeleteLog = viewModel::deleteLog,
                onNavigateBack = {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    } else {
                        navController.navigate(CaloriesRoutes.Main) {
                            popUpTo(CaloriesRoutes.Main) { inclusive = true }
                        }
                    }
                }
            )
        }
    }
}