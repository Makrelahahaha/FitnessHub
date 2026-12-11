package com.example.fitnesshub.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fitnesshub.CalorieRepository
import com.example.fitnesshub.TrainingRepository
import com.example.fitnesshub.UserRepository
import com.example.fitnesshub.WaterRepository
import com.example.fitnesshub.data.local.entity.CalorieLog
import com.example.fitnesshub.domain.ActivityRules
import com.example.fitnesshub.domain.DayCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar

data class WeeklyBar(
    val label: String,
    val calories: Int,
    val isToday: Boolean
)

data class WorkoutHistoryRow(
    val id: String,
    val title: String,
    val minutes: Int?,
    val calories: Int?,
    val xpEarned: Int
)

data class ProgressUiState(
    val userName: String = "Athlete",
    val streakDays: Int = 0,
    val totalXp: Int = 0,
    val xpEarnedToday: Int = 0,
    val todayCalories: Int = 0,
    val todayWaterMl: Int = 0,
    val calorieGoal: Int = 2000,
    val weekBars: List<WeeklyBar> = emptyList(),
    val history: List<WorkoutHistoryRow> = emptyList()
)

class ProgressViewModel(
    userRepository: UserRepository,
    trainingRepository: TrainingRepository,
    calorieRepository: CalorieRepository,
    waterRepository: WaterRepository,
    private val weekStartMillis: Long,
    private val weekEndMillis: Long,
    private val todayStartMillis: Long,
    private val todayEndMillis: Long,
    private val todayIndex: Long
) : ViewModel() {

    val uiState: StateFlow<ProgressUiState> = combine(
        userRepository.observeUser(),
        trainingRepository.observeWorkoutHistory(),
        trainingRepository.observeAllWorkouts(),
        calorieRepository.observeRange(weekStartMillis, weekEndMillis),
        waterRepository.observeRange(todayStartMillis, todayEndMillis)
    ) { user, history, workouts, calorieLogs, waterLogs ->
        val titlesById = workouts.associate { it.id to it.title }
        val historyRows = history.map { row ->
            WorkoutHistoryRow(
                id = row.id,
                title = row.workoutId?.let { titlesById[it] } ?: "Workout",
                minutes = row.durationActual,
                calories = row.caloriesBurned,
                xpEarned = row.xpEarned
            )
        }
        val workoutXpToday = history
            .filter { DayCalculator.dayIndex(it.completedAt) == todayIndex }
            .sumOf { it.xpEarned }

        ProgressUiState(
            userName = user?.name ?: "Athlete",
            streakDays = user?.streakDays ?: 0,
            totalXp = user?.totalXp ?: 0,
            // Section 8: the chip shows the XP earned today — workout XP plus
            // the first-water-log bonus when water was logged today.
            xpEarnedToday = workoutXpToday +
                if (waterLogs.isNotEmpty()) ActivityRules.XP_PER_FIRST_WATER_LOG else 0,
            todayCalories = calorieLogs
                .filter { DayCalculator.dayIndex(it.loggedAt) == todayIndex }
                .sumOf { it.calories },
            todayWaterMl = waterLogs.sumOf { it.amount },
            calorieGoal = user?.dailyCalorieGoal ?: 2000,
            weekBars = buildWeekBars(calorieLogs),
            history = historyRows
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProgressUiState()
    )

    /** Calories per day for the current week (Monday to Sunday). */
    private fun buildWeekBars(calorieLogs: List<CalorieLog>): List<WeeklyBar> {
        val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val dayStarts = (0 until 7).map { offset ->
            Calendar.getInstance().apply {
                timeInMillis = weekStartMillis
                add(Calendar.DAY_OF_MONTH, offset)
            }.timeInMillis
        }
        return dayStarts.mapIndexed { index, start ->
            val end = DayCalculator.endOfDayMillis(start)
            WeeklyBar(
                label = labels[index],
                calories = calorieLogs
                    .filter { it.loggedAt in start..end }
                    .sumOf { it.calories },
                isToday = DayCalculator.dayIndex(start) == todayIndex
            )
        }
    }

    companion object {
        fun factory(
            userRepository: UserRepository,
            trainingRepository: TrainingRepository,
            calorieRepository: CalorieRepository,
            waterRepository: WaterRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val now = System.currentTimeMillis()
                val weekStart = DayCalculator.startOfWeekMillis(now)
                val weekEnd = Calendar.getInstance().apply {
                    timeInMillis = weekStart
                    add(Calendar.DAY_OF_MONTH, 6)
                }.let { DayCalculator.endOfDayMillis(it.timeInMillis) }
                return ProgressViewModel(
                    userRepository = userRepository,
                    trainingRepository = trainingRepository,
                    calorieRepository = calorieRepository,
                    waterRepository = waterRepository,
                    weekStartMillis = weekStart,
                    weekEndMillis = weekEnd,
                    todayStartMillis = DayCalculator.startOfDayMillis(now),
                    todayEndMillis = DayCalculator.endOfDayMillis(now),
                    todayIndex = DayCalculator.dayIndex(now)
                ) as T
            }
        }
    }
}