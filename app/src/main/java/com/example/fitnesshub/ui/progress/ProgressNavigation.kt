package com.example.fitnesshub.ui.progress

import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.fitnesshub.FitnessHubApplication
import com.example.fitnesshub.navigation.TopLevelDestination

object ProgressRoutes {
    const val Main = "progress/main"
    const val Challenges = "progress/challenges"
}

fun NavGraphBuilder.progressGraph(navController: NavHostController) {
    navigation(
        route = TopLevelDestination.Progress.route,
        startDestination = ProgressRoutes.Main
    ) {
        composable(ProgressRoutes.Main) {
            val context = LocalContext.current
            val appContainer =
                (context.applicationContext as FitnessHubApplication).container
            val viewModel: ProgressViewModel = viewModel(
                factory = ProgressViewModel.factory(
                    userRepository = appContainer.userRepository,
                    trainingRepository = appContainer.trainingRepository,
                    calorieRepository = appContainer.calorieRepository,
                    waterRepository = appContainer.waterRepository
                )
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            ProgressScreen(
                uiState = uiState,
                onNavigateToChallenges = {
                    navController.navigate(ProgressRoutes.Challenges)
                }
            )
        }

        composable(ProgressRoutes.Challenges) {
            val context = LocalContext.current
            val appContainer =
                (context.applicationContext as FitnessHubApplication).container
            val viewModel: ChallengesViewModel = viewModel(
                factory = ChallengesViewModel.factory(appContainer.challengeRepository)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            ChallengesScreen(
                uiState = uiState,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}