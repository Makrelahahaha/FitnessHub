package com.example.fitnesshub.ui.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.fitnesshub.CalorieRepository
import com.example.fitnesshub.FitnessHubApplication
import com.example.fitnesshub.UserRepository
import com.example.fitnesshub.WaterRepository
import com.example.fitnesshub.data.repository.UserSettingsRepository
import com.example.fitnesshub.ui.profile.SettingsOptions
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar

data class HomeUiState(
    val userName: String = "Athlete",
    val streakDays: Int = 0,
    val totalXp: Int = 0,
    val caloriesToday: Int = 0,
    val calorieGoal: Int = 2000,
    val waterTodayMl: Int = 0,
    val waterGoalMl: Int = 2500,
    val unitsSystem: String = SettingsOptions.DefaultUnitsSystem
)

class HomeViewModel(
    userRepository: UserRepository,
    calorieRepository: CalorieRepository,
    waterRepository: WaterRepository,
    settingsRepository: UserSettingsRepository,
    startOfDay: Long,
    endOfDay: Long
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        userRepository.observeUser(),
        calorieRepository.observeTotalCalories(startOfDay, endOfDay),
        waterRepository.observeTotalAmount(startOfDay, endOfDay),
        settingsRepository.observeSettings().map { it.unitsSystem }
    ) { user, calories, waterMl, unitsSystem ->
        HomeUiState(
            userName = user?.name?.takeIf { it.isNotBlank() } ?: "Athlete",
            streakDays = user?.streakDays ?: 0,
            totalXp = user?.totalXp ?: 0,
            caloriesToday = calories,
            calorieGoal = user?.dailyCalorieGoal ?: 2000,
            waterTodayMl = waterMl,
            waterGoalMl = user?.dailyWaterGoal ?: 2500,
            unitsSystem = unitsSystem
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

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