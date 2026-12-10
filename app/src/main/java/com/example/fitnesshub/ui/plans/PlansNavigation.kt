package com.example.fitnesshub.ui.plans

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

object PlansRoutes {
    const val Main = "plans/main"

    const val PlanIdArg = "planId"
    const val Details = "plans/details/{$PlanIdArg}"

    fun details(planId: String): String {
        val safeId = planId.ifBlank { "unknown" }
        return "plans/details/${Uri.encode(safeId)}"
    }
}

fun NavGraphBuilder.plansGraph(navController: NavHostController) {
    navigation(
        route = TopLevelDestination.Plans.route,
        startDestination = PlansRoutes.Main
    ) {
        composable(PlansRoutes.Main) {
            val context = LocalContext.current
            val appContainer = (context.applicationContext as FitnessHubApplication).container
            val viewModel: PlansViewModel = viewModel(
                factory = PlansViewModel.factory(appContainer.planRepository)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            PlansScreen(
                uiState = uiState,
                onSelectType = viewModel::selectType,
                onCreatePlan = viewModel::createPlan,
                onDeletePlan = viewModel::deletePlan,
                onNavigateToPlanDetails = { planId ->
                    navController.navigate(PlansRoutes.details(planId))
                }
            )
        }

        composable(
            route = PlansRoutes.Details,
            arguments = listOf(
                navArgument(PlansRoutes.PlanIdArg) {
                    type = NavType.StringType
                }
            )
        ) { entry ->
            val rawId = entry.arguments?.getString(PlansRoutes.PlanIdArg).orEmpty()
            val planId = Uri.decode(rawId)
            val context = LocalContext.current
            val appContainer = (context.applicationContext as FitnessHubApplication).container
            val viewModel: PlanDetailsViewModel = viewModel(
                key = "plan-details-$planId",
                factory = PlanDetailsViewModel.factory(
                    planRepository = appContainer.planRepository,
                    planId = planId
                )
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            PlanDetailsScreen(
                uiState = uiState,
                onAddWorkout = viewModel::addWorkout,
                onDeleteWorkout = viewModel::deleteWorkout,
                onAssignExercise = viewModel::assignExerciseToWorkout,
                onNavigateBack = {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    } else {
                        navController.navigate(PlansRoutes.Main) {
                            popUpTo(PlansRoutes.Main) { inclusive = true }
                        }
                    }
                }
            )
        }
    }
}