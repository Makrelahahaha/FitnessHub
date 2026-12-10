package com.example.fitnesshub.ui.training

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.example.fitnesshub.FitnessHubApplication
import com.example.fitnesshub.navigation.TopLevelDestination

object TrainingRoutes {
    const val Main = "training/main"
    const val Calendar = "training/calendar"
    const val Library = "training/library"

    const val WorkoutIdArg = "workoutId"
    const val Details = "training/details/{$WorkoutIdArg}"

    fun details(workoutId: String): String {
        val safeId = workoutId.ifBlank { "unknown" }
        return "training/details/${Uri.encode(safeId)}"
    }
}

fun NavGraphBuilder.trainingGraph(navController: NavHostController) {
    navigation(
        route = TopLevelDestination.Training.route,
        startDestination = TrainingRoutes.Main
    ) {
        composable(TrainingRoutes.Main) {
            val context = LocalContext.current
            val repo = (context.applicationContext as FitnessHubApplication).container.trainingRepository
            val viewModel: TrainingMainViewModel = viewModel(
                factory = TrainingMainViewModel.factory(repo)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            TrainingScreen(
                uiState = uiState,
                onNavigateToCalendar = {
                    navController.navigate(TrainingRoutes.Calendar)
                },
                onNavigateToLibrary = {
                    navController.navigate(TrainingRoutes.Library)
                },
                onNavigateToWorkoutDetails = { workoutId ->
                    navController.navigate(TrainingRoutes.details(workoutId))
                }
            )
        }

        composable(TrainingRoutes.Calendar) {
            val context = LocalContext.current
            val repo = (context.applicationContext as FitnessHubApplication).container.trainingRepository
            val viewModel: TrainingCalendarViewModel = viewModel(
                factory = TrainingCalendarViewModel.factory(repo)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            TrainingCalendarScreen(
                uiState = uiState,
                onScheduleWorkout = viewModel::scheduleWorkout,
                onUpdateStatus = viewModel::updateStatus,
                onDeleteScheduled = viewModel::deleteScheduled,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(TrainingRoutes.Library) {
            val context = LocalContext.current
            val repo = (context.applicationContext as FitnessHubApplication).container.trainingRepository
            val viewModel: ExerciseLibraryViewModel = viewModel(
                factory = ExerciseLibraryViewModel.factory(repo)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            ExerciseLibraryScreen(
                uiState = uiState,
                onSearchQueryChange = viewModel::onSearchQueryChange,
                onSelectBodyPart = viewModel::selectBodyPart,
                onSelectEquipment = viewModel::selectEquipment,
                onAddExercise = viewModel::addExercise,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = TrainingRoutes.Details,
            arguments = listOf(
                navArgument(TrainingRoutes.WorkoutIdArg) {
                    type = NavType.StringType
                }
            )
        ) { entry ->
            val rawId = entry.arguments?.getString(TrainingRoutes.WorkoutIdArg).orEmpty()
            val workoutId = Uri.decode(rawId)
            val context = LocalContext.current
            val repo = (context.applicationContext as FitnessHubApplication).container.trainingRepository
            val viewModel: WorkoutDetailsViewModel = viewModel(
                key = "workout-details-$workoutId",
                factory = WorkoutDetailsViewModel.factory(repo, workoutId)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            WorkoutDetailsScreen(
                uiState = uiState,
                onScheduleWorkout = viewModel::scheduleWorkout,
                onCompleteWorkout = viewModel::markWorkoutCompleted,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}