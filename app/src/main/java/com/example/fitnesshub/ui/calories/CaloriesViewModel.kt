package com.example.fitnesshub.ui.calories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fitnesshub.CalorieRepository
import com.example.fitnesshub.MacroTotals
import com.example.fitnesshub.data.local.dao.UserDao
import com.example.fitnesshub.data.local.entity.CalorieLog
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class CaloriesUiState(
    val totalCalories: Int = 0,
    val calorieGoal: Int = 2000,
    val protein: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0,
    val logs: List<CalorieLog> = emptyList()
)

class CaloriesViewModel(
    private val calorieRepository: CalorieRepository,
    userDao: UserDao,
    userId: String,
    startOfDay: Long,
    endOfDay: Long
) : ViewModel() {

    val uiState: StateFlow<CaloriesUiState> = combine(
        calorieRepository.observeTotalCalories(startOfDay, endOfDay),
        userDao.observeUser(userId).map { it?.dailyCalorieGoal ?: 2000 },
        calorieRepository.observeMacros(startOfDay, endOfDay),
        calorieRepository.observeRange(startOfDay, endOfDay)
    ) { totalCalories, calorieGoal, macros: MacroTotals, logs ->
        CaloriesUiState(
            totalCalories = totalCalories,
            calorieGoal = calorieGoal,
            protein = macros.protein,
            carbs = macros.carbs,
            fat = macros.fat,
            logs = logs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CaloriesUiState()
    )

    fun addLog(
        mealName: String = "Meal",
        calories: Int,
        protein: Double? = null,
        carbs: Double? = null,
        fat: Double? = null
    ) {
        viewModelScope.launch {
            calorieRepository.addLog(
                mealName = mealName,
                calories = calories,
                protein = protein,
                carbs = carbs,
                fat = fat
            )
        }
    }

    fun deleteLog(log: CalorieLog) {
        viewModelScope.launch {
            calorieRepository.deleteLog(log)
        }
    }

    companion object {
        fun factory(
            calorieRepository: CalorieRepository,
            userDao: UserDao,
            userId: String
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val (startOfDay, endOfDay) = todayRangeMillis()
                return CaloriesViewModel(
                    calorieRepository = calorieRepository,
                    userDao = userDao,
                    userId = userId,
                    startOfDay = startOfDay,
                    endOfDay = endOfDay
                ) as T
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