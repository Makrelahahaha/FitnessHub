package com.example.fitnesshub.ui.profile

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.fitnesshub.FitnessHubApplication
import com.example.fitnesshub.UserRepository
import com.example.fitnesshub.data.local.entity.User
import com.example.fitnesshub.data.repository.UserSettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PersonalDataUiState(
    val isLoading: Boolean = true,
    val unitsSystem: String = SettingsOptions.DefaultUnitsSystem,
    val name: String = "",
    val weightText: String = "",
    val heightText: String = "",
    val dailyCalorieGoalText: String = "2000",
    val dailyWaterGoalText: String = "2500",
    val streakDays: Int = 0,
    val totalXp: Int = 0
)

class PersonalDataViewModel(
    private val userRepository: UserRepository,
    private val settingsRepository: UserSettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PersonalDataUiState())
    val uiState: StateFlow<PersonalDataUiState> = _uiState.asStateFlow()

    private var lastSyncedUser: User? = null
    private var lastSyncedUnitsSystem: String? = null

    init {
        combine(
            userRepository.observeUser(),
            settingsRepository.observeSettings()
        ) { user, settings -> user to settings.unitsSystem }
            .onEach { (user, unitsSystem) ->
                if (user != null) {
                    val userChanged = user != lastSyncedUser
                    val unitsChanged = unitsSystem != lastSyncedUnitsSystem

                    _uiState.update { current ->
                        val shouldSyncFields = current.isLoading || userChanged || unitsChanged
                        current.copy(
                            isLoading = false,
                            unitsSystem = unitsSystem,
                            name = if (current.isLoading || userChanged) user.name else current.name,
                            weightText = if (shouldSyncFields) {
                                UnitConverter.formatWeightInput(user.weight, unitsSystem)
                            } else {
                                current.weightText
                            },
                            heightText = if (shouldSyncFields) {
                                UnitConverter.formatHeightInput(user.height, unitsSystem)
                            } else {
                                current.heightText
                            },
                            dailyCalorieGoalText = if (current.isLoading || userChanged) {
                                user.dailyCalorieGoal.toString()
                            } else {
                                current.dailyCalorieGoalText
                            },
                            dailyWaterGoalText = if (current.isLoading || userChanged) {
                                user.dailyWaterGoal.toString()
                            } else {
                                current.dailyWaterGoalText
                            },
                            streakDays = user.streakDays,
                            totalXp = user.totalXp
                        )
                    }

                    lastSyncedUser = user
                    lastSyncedUnitsSystem = unitsSystem
                }
            }
            .launchIn(viewModelScope)
    }

    fun onNameChanged(value: String) {
        _uiState.update { it.copy(name = value) }
    }

    fun onWeightChanged(value: String) {
        _uiState.update { it.copy(weightText = value) }
    }

    fun onHeightChanged(value: String) {
        _uiState.update { it.copy(heightText = value) }
    }

    fun onDailyCalorieGoalChanged(value: String) {
        _uiState.update { it.copy(dailyCalorieGoalText = value) }
    }

    fun onDailyWaterGoalChanged(value: String) {
        _uiState.update { it.copy(dailyWaterGoalText = value) }
    }

    fun save() {
        val current = _uiState.value
        val weightKg = UnitConverter.parseWeightToKg(current.weightText, current.unitsSystem)
        val heightCm = UnitConverter.parseHeightToCm(current.heightText, current.unitsSystem)
        val calories = current.dailyCalorieGoalText.trim().toIntOrNull() ?: 2000
        val water = current.dailyWaterGoalText.trim().toIntOrNull() ?: 2500

        viewModelScope.launch {
            userRepository.updateProfile(
                name = current.name,
                weight = weightKg,
                height = heightCm,
                dailyCalorieGoal = calories,
                dailyWaterGoal = water
            )
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = context.applicationContext as FitnessHubApplication
                PersonalDataViewModel(
                    userRepository = app.container.userRepository,
                    settingsRepository = app.container.userSettingsRepository
                )
            }
        }
    }
}