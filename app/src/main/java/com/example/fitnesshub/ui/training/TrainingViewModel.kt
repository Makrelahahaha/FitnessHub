package com.example.fitnesshub.ui.training

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fitnesshub.TrainingRepository
import com.example.fitnesshub.data.local.entity.Exercise
import com.example.fitnesshub.data.local.entity.ScheduledWorkout
import com.example.fitnesshub.data.local.entity.Workout
import com.example.fitnesshub.data.local.relation.ScheduledWorkoutWithWorkout
import com.example.fitnesshub.data.local.relation.WorkoutExerciseWithExercise
import com.example.fitnesshub.data.model.BodyPart
import com.example.fitnesshub.data.model.Equipment
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TrainingMainUiState(
    val workouts: List<Workout> = emptyList(),
    val exerciseCount: Int = 0,
    val upcomingScheduledCount: Int = 0
)

class TrainingMainViewModel(
    private val trainingRepository: TrainingRepository
) : ViewModel() {

    val uiState: StateFlow<TrainingMainUiState> = combine(
        trainingRepository.observeAllWorkouts(),
        trainingRepository.observeAllExercises(),
        trainingRepository.observeScheduledWorkouts()
    ) { workouts, exercises, scheduled ->
        TrainingMainUiState(
            workouts = workouts,
            exerciseCount = exercises.size,
            upcomingScheduledCount = scheduled.count { it.scheduledWorkout.status == "planned" }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TrainingMainUiState()
    )

    companion object {
        fun factory(repository: TrainingRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return TrainingMainViewModel(repository) as T
                }
            }
    }
}

data class ExerciseLibraryUiState(
    val exercises: List<Exercise> = emptyList(),
    val searchQuery: String = "",
    val selectedBodyPart: BodyPart? = null,
    val selectedEquipment: Equipment? = null
)

class ExerciseLibraryViewModel(
    private val trainingRepository: TrainingRepository
) : ViewModel() {

    private val searchQueryFlow = MutableStateFlow("")
    private val bodyPartFlow = MutableStateFlow<BodyPart?>(null)
    private val equipmentFlow = MutableStateFlow<Equipment?>(null)

    val uiState: StateFlow<ExerciseLibraryUiState> = combine(
        trainingRepository.observeAllExercises(),
        searchQueryFlow,
        bodyPartFlow,
        equipmentFlow
    ) { allExercises, query, bodyPart, equipment ->
        val filtered = allExercises.filter { exercise ->
            val matchesQuery = query.isBlank() ||
                    exercise.name.contains(query.trim(), ignoreCase = true)
            val matchesBody = bodyPart == null || exercise.bodyPart == bodyPart
            val matchesEquipment = equipment == null || exercise.equipment == equipment
            matchesQuery && matchesBody && matchesEquipment
        }
        ExerciseLibraryUiState(
            exercises = filtered,
            searchQuery = query,
            selectedBodyPart = bodyPart,
            selectedEquipment = equipment
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExerciseLibraryUiState()
    )

    fun onSearchQueryChange(query: String) {
        searchQueryFlow.value = query
    }

    fun selectBodyPart(bodyPart: BodyPart?) {
        bodyPartFlow.value = bodyPart
    }

    fun selectEquipment(equipment: Equipment?) {
        equipmentFlow.value = equipment
    }

    fun addExercise(
        name: String,
        bodyPart: BodyPart,
        equipment: Equipment,
        defaultSets: Int,
        defaultReps: Int
    ) {
        viewModelScope.launch {
            trainingRepository.addExercise(
                name = name,
                bodyPart = bodyPart,
                equipment = equipment,
                defaultSets = defaultSets,
                defaultReps = defaultReps
            )
        }
    }

    companion object {
        fun factory(repository: TrainingRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ExerciseLibraryViewModel(repository) as T
                }
            }
    }
}

data class WorkoutDetailsUiState(
    val workout: Workout? = null,
    val exercises: List<WorkoutExerciseWithExercise> = emptyList(),
    val isMissing: Boolean = false,
    val completedBannerVisible: Boolean = false
)

class WorkoutDetailsViewModel(
    private val trainingRepository: TrainingRepository,
    private val workoutId: String
) : ViewModel() {

    private val completedBannerFlow = MutableStateFlow(false)

    val uiState: StateFlow<WorkoutDetailsUiState> = combine(
        trainingRepository.observeWorkoutWithExercises(workoutId),
        completedBannerFlow
    ) { relation, completed ->
        if (relation == null) {
            WorkoutDetailsUiState(
                isMissing = true,
                completedBannerVisible = completed
            )
        } else {
            WorkoutDetailsUiState(
                workout = relation.workout,
                exercises = relation.entries,
                isMissing = false,
                completedBannerVisible = completed
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WorkoutDetailsUiState()
    )

    fun markWorkoutCompleted(workout: Workout) {
        viewModelScope.launch {
            trainingRepository.completeWorkout(workout = workout)
            completedBannerFlow.value = true
        }
    }

    fun scheduleWorkout(workoutId: String) {
        viewModelScope.launch {
            trainingRepository.scheduleWorkout(workoutId = workoutId)
        }
    }

    companion object {
        fun factory(
            repository: TrainingRepository,
            workoutId: String
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return WorkoutDetailsViewModel(repository, workoutId) as T
            }
        }
    }
}

data class TrainingCalendarUiState(
    val scheduled: List<ScheduledWorkoutWithWorkout> = emptyList(),
    val availableWorkouts: List<Workout> = emptyList()
)

class TrainingCalendarViewModel(
    private val trainingRepository: TrainingRepository
) : ViewModel() {

    val uiState: StateFlow<TrainingCalendarUiState> = combine(
        trainingRepository.observeScheduledWorkouts(),
        trainingRepository.observeAllWorkouts()
    ) { scheduled, workouts ->
        TrainingCalendarUiState(
            scheduled = scheduled,
            availableWorkouts = workouts
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TrainingCalendarUiState()
    )

    fun scheduleWorkout(workoutId: String) {
        viewModelScope.launch {
            trainingRepository.scheduleWorkout(workoutId = workoutId)
        }
    }

    fun updateStatus(id: String, status: String) {
        viewModelScope.launch {
            trainingRepository.updateScheduledStatus(id = id, status = status)
        }
    }

    fun deleteScheduled(item: ScheduledWorkout) {
        viewModelScope.launch {
            trainingRepository.deleteScheduledWorkout(item)
        }
    }

    companion object {
        fun factory(repository: TrainingRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return TrainingCalendarViewModel(repository) as T
                }
            }
    }
}