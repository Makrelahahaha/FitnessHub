package com.example.fitnesshub.ui.plans

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fitnesshub.PlanRepository
import com.example.fitnesshub.data.local.entity.Exercise
import com.example.fitnesshub.data.local.entity.Plan
import com.example.fitnesshub.data.local.entity.Workout
import com.example.fitnesshub.data.local.relation.WorkoutExerciseWithExercise
import com.example.fitnesshub.data.local.relation.WorkoutWithExercises
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import kotlinx.coroutines.flow.map

data class PlanWorkoutItem(
    val workout: Workout,
    val exercises: List<WorkoutExerciseWithExercise> = emptyList()
)

data class PlanDetailsUiState(
    val plan: Plan? = null,
    val workouts: List<PlanWorkoutItem> = emptyList(),
    val availableExercises: List<Exercise> = emptyList(),
    val isMissing: Boolean = false
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class PlanDetailsViewModel(
    private val planRepository: PlanRepository,
    private val planId: String
) : ViewModel() {

    private val workoutsWithExercisesFlow: Flow<List<PlanWorkoutItem>> =
        planRepository.observePlanWithWorkouts(planId).flatMapLatest { relation ->
            if (relation == null) {
                flowOf(emptyList())
            } else if (relation.workouts.isEmpty()) {
                flowOf(emptyList())
            } else {
                val perWorkoutFlows: List<Flow<PlanWorkoutItem>> = relation.workouts.map { workout ->
                    planRepository.observeWorkoutWithExercises(workout.id).mapToWorkoutItem(workout)
                }
                combine(perWorkoutFlows) { items -> items.toList() }
            }
        }

    val uiState: StateFlow<PlanDetailsUiState> = combine(
        planRepository.observePlanWithWorkouts(planId),
        workoutsWithExercisesFlow,
        planRepository.observeAllExercises()
    ) { relation, workoutItems, exercises ->
        if (relation == null) {
            PlanDetailsUiState(
                availableExercises = exercises,
                isMissing = true
            )
        } else {
            PlanDetailsUiState(
                plan = relation.plan,
                workouts = workoutItems,
                availableExercises = exercises,
                isMissing = false
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PlanDetailsUiState()
    )

    fun addWorkout(
        title: String,
        estimatedDuration: Int? = null,
        estimatedCalories: Int? = null
    ) {
        viewModelScope.launch {
            planRepository.addWorkoutToPlan(
                planId = planId,
                title = title,
                estimatedDuration = estimatedDuration,
                estimatedCalories = estimatedCalories
            )
        }
    }

    fun deleteWorkout(workout: Workout) {
        viewModelScope.launch {
            planRepository.deleteWorkout(workout)
        }
    }

    fun assignExerciseToWorkout(
        workoutId: String,
        exerciseId: String,
        sets: Int,
        reps: Int,
        restTimeSeconds: Int = 60
    ) {
        viewModelScope.launch {
            planRepository.assignExerciseToWorkout(
                workoutId = workoutId,
                exerciseId = exerciseId,
                sets = sets,
                reps = reps,
                restTimeSeconds = restTimeSeconds
            )
        }
    }

    companion object {
        fun factory(
            planRepository: PlanRepository,
            planId: String
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return PlanDetailsViewModel(planRepository, planId) as T
            }
        }
    }
}

private fun Flow<WorkoutWithExercises?>.mapToWorkoutItem(
    workout: Workout
): Flow<PlanWorkoutItem> = this.map { relation ->
    PlanWorkoutItem(
        workout = workout,
        exercises = relation?.entries.orEmpty()
    )
}