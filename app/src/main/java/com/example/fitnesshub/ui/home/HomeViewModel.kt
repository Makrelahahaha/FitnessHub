package com.example.fitnesshub.ui.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.fitnesshub.CalorieRepository
import com.example.fitnesshub.FitnessHubApplication
import com.example.fitnesshub.TrainingRepository
import com.example.fitnesshub.UserRepository
import com.example.fitnesshub.WaterRepository
import com.example.fitnesshub.data.local.entity.WaterLog
import com.example.fitnesshub.data.local.entity.WorkoutHistory
import com.example.fitnesshub.data.repository.UserSettingsRepository
import com.example.fitnesshub.domain.DayCalculator
import com.example.fitnesshub.ui.profile.SettingsOptions
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar

enum class ActivityKind { WORKOUT, WATER }

data class FocusWorkout(
    val id: String,
    val title: String,
    val minutes: Int?,
    val calories: Int?
)

data class ActivityRow(
    val kind: ActivityKind,
    val title: String,
    val timeLabel: String,
    val xp: Int
)

data class HomeUiState(
    val userName: String = "Athlete",
    val streakDays: Int = 0,
    val caloriesToday: Int = 0,
    val calorieGoal: Int = 2000,
    val waterTodayMl: Int = 0,
    val waterGoalMl: Int = 2500,
    val unitsSystem: String = SettingsOptions.DefaultUnitsSystem,
    val focusWorkout: FocusWorkout? = null,
    val recentActivity: List<ActivityRow> = emptyList()
)

/** Intermediate slice so the eight source flows can be combined in pairs. */
private data class ProfileSlice(
    val name: String,
    val streakDays: Int,
    val caloriesToday: Int,
    val calorieGoal: Int,
    val waterTodayMl: Int,
    val waterGoalMl: Int,
    val unitsSystem: String
)

private data class ActivitySlice(
    val focusWorkout: FocusWorkout?,
    val recentActivity: List<ActivityRow>
)

class HomeViewModel(
    userRepository: UserRepository,
    calorieRepository: CalorieRepository,
    waterRepository: WaterRepository,
    trainingRepository: TrainingRepository,
    settingsRepository: UserSettingsRepository,
    startOfDay: Long,
    endOfDay: Long
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        combine(
            userRepository.observeUser(),
            calorieRepository.observeTotalCalories(startOfDay, endOfDay),
            waterRepository.observeTotalAmount(startOfDay, endOfDay),
            settingsRepository.observeSettings().map { it.unitsSystem }
        ) { user, calories, waterMl, unitsSystem ->
            ProfileSlice(
                name = user?.name?.takeIf { it.isNotBlank() } ?: "Athlete",
                streakDays = user?.streakDays ?: 0,
                caloriesToday = calories,
                calorieGoal = user?.dailyCalorieGoal ?: 2000,
                waterTodayMl = waterMl,
                waterGoalMl = user?.dailyWaterGoal ?: 2500,
                unitsSystem = unitsSystem
            )
        },
        combine(
            trainingRepository.observeScheduledWorkouts(),
            trainingRepository.observeAllWorkouts(),
            trainingRepository.observeWorkoutHistory(),
            waterRepository.observeAll()
        ) { scheduled, workouts, history, waterLogs ->
            buildActivitySlice(scheduled, workouts, history, waterLogs, startOfDay, endOfDay)
        }
    ) { profile, activity ->
        HomeUiState(
            userName = profile.name,
            streakDays = profile.streakDays,
            caloriesToday = profile.caloriesToday,
            calorieGoal = profile.calorieGoal,
            waterTodayMl = profile.waterTodayMl,
            waterGoalMl = profile.waterGoalMl,
            unitsSystem = profile.unitsSystem,
            focusWorkout = activity.focusWorkout,
            recentActivity = activity.recentActivity
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    private fun buildActivitySlice(
        scheduled: List<com.example.fitnesshub.data.local.relation.ScheduledWorkoutWithWorkout>,
        workouts: List<com.example.fitnesshub.data.local.entity.Workout>,
        history: List<WorkoutHistory>,
        waterLogs: List<WaterLog>,
        startOfDay: Long,
        endOfDay: Long
    ): ActivitySlice {
        // Today's Focus: the first planned workout scheduled for today, or the
        // first seeded workout as a fallback (section 6.1).
        val focus = scheduled
            .filter {
                it.scheduledWorkout.status == "planned" &&
                    it.scheduledWorkout.scheduledAt in startOfDay..endOfDay
            }
            .sortedBy { it.scheduledWorkout.scheduledAt }
            .firstOrNull()?.workout
            ?: workouts.firstOrNull()
        val focusWorkout = focus?.let {
            FocusWorkout(
                id = it.id,
                title = it.title,
                minutes = it.estimatedDuration,
                calories = it.estimatedCalories
            )
        }

        // Recent Activity: completed workouts plus the water logs that earned
        // the first-log-of-the-day bonus, newest first (section 8).
        val now = System.currentTimeMillis()
        val titlesById = workouts.associate { it.id to it.title }
        val rows = mutableListOf<Pair<Long, ActivityRow>>()

        history.forEach { entry ->
            rows += entry.completedAt to ActivityRow(
                kind = ActivityKind.WORKOUT,
                title = entry.workoutId?.let { titlesById[it] } ?: "Workout",
                timeLabel = relativeTime(entry.completedAt, now),
                xp = entry.xpEarned
            )
        }

        val firstLogOfDay = mutableSetOf<Long>()
        waterLogs.sortedBy { it.loggedAt }.forEach { log ->
            val day = DayCalculator.dayIndex(log.loggedAt)
            if (firstLogOfDay.add(day)) {
                rows += log.loggedAt to ActivityRow(
                    kind = ActivityKind.WATER,
                    title = "Water Intake",
                    timeLabel = relativeTime(log.loggedAt, now),
                    xp = 50
                )
            }
        }

        val recent = rows
            .sortedByDescending { it.first }
            .take(3)
            .map { it.second }

        return ActivitySlice(focusWorkout = focusWorkout, recentActivity = recent)
    }

    private fun relativeTime(timestamp: Long, now: Long): String {
        val minutes = ((now - timestamp) / 60_000L).coerceAtLeast(0)
        return when {
            minutes < 1 -> "Just now"
            minutes < 60 -> "$minutes min ago"
            minutes < 1440 -> {
                val hours = minutes / 60
                if (hours == 1L) "1 hour ago" else "$hours hours ago"
            }
            else -> {
                val days = minutes / 1440
                if (days == 1L) "1 day ago" else "$days days ago"
            }
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = context.applicationContext as FitnessHubApplication
                val container = app.container
                val (startOfDay, endOfDay) = todayRangeMillis()

                HomeViewModel(
                    userRepository = container.userRepository,
                    calorieRepository = container.calorieRepository,
                    waterRepository = container.waterRepository,
                    trainingRepository = container.trainingRepository,
                    settingsRepository = container.userSettingsRepository,
                    startOfDay = startOfDay,
                    endOfDay = endOfDay
                )
            }
        }

        private fun todayRangeMillis(): Pair<Long, Long> {
            val start = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis

            val end = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }.timeInMillis

            return start to end
        }
    }
}