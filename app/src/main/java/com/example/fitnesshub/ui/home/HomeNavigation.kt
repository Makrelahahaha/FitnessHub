package com.example.fitnesshub.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.fitnesshub.navigation.TopLevelDestination
import com.example.fitnesshub.ui.calories.CaloriesRoutes
import com.example.fitnesshub.ui.profile.PersonalDataScreen
import com.example.fitnesshub.ui.profile.ProfileRoutes
import com.example.fitnesshub.ui.profile.SettingsScreen
import com.example.fitnesshub.ui.progress.ProgressRoutes
import com.example.fitnesshub.ui.training.TrainingRoutes

object HomeRoutes {
    const val Main = "home/main"
}

fun NavGraphBuilder.homeGraph(navController: NavHostController) {
    navigation(
        route = TopLevelDestination.Home.route,
        startDestination = HomeRoutes.Main
    ) {
        composable(HomeRoutes.Main) {
            val context = LocalContext.current
            val viewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.factory(context.applicationContext)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            HomeScreen(
                uiState = uiState,
                onNavigateToPersonalData = {
                    navController.navigate(ProfileRoutes.PersonalData)
                },
                onNavigateToSettings = {
                    navController.navigate(ProfileRoutes.Settings)
                },
                onNavigateToWaterTracker = {
                    navController.navigate(CaloriesRoutes.WaterTracker)
                },
                onNavigateToCalendar = {
                    navController.navigate(TrainingRoutes.Calendar)
                },
                onNavigateToChallenges = {
                    navController.navigate(ProgressRoutes.Challenges)
                },
                onStartWorkout = { workoutId ->
                    navController.navigate(TrainingRoutes.details(workoutId))
                }
            )
        }

        composable(ProfileRoutes.PersonalData) {
            PersonalDataScreen(
                onNavigateBack = {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    } else {
                        navController.navigate(HomeRoutes.Main) {
                            popUpTo(HomeRoutes.Main) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(ProfileRoutes.Settings) {
            SettingsScreen(
                onNavigateBack = {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    } else {
                        navController.navigate(HomeRoutes.Main) {
                            popUpTo(HomeRoutes.Main) { inclusive = true }
                        }
                    }
                }
            )
        }
    }
}