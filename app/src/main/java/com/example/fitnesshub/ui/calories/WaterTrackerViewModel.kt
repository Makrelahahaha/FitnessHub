package com.example.fitnesshub.ui.calories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fitnesshub.WaterRepository
import com.example.fitnesshub.data.local.dao.UserDao
import com.example.fitnesshub.data.local.entity.WaterLog
import com.example.fitnesshub.data.repository.UserSettingsRepository
import com.example.fitnesshub.ui.profile.SettingsOptions
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class WaterTrackerUiState(
    val totalAmount: Int = 0,
    val waterGoal: Int = 2500,
    val unitsSystem: String = SettingsOptions.DefaultUnitsSystem,
    val logs: List<WaterLog> = emptyList()
)

class WaterTrackerViewModel(
    private val repository: WaterRepository,
    userDao: UserDao,
    settingsRepository: UserSettingsRepository,
    userId: String,
    startOfDay: Long,
    endOfDay: Long
) : ViewModel() {

    val uiState: StateFlow<WaterTrackerUiState> = combine(
        repository.observeTotalAmount(startOfDay, endOfDay),
        userDao.observeUser(userId).map { it?.dailyWaterGoal ?: 2500 },
        settingsRepository.observeSettings().map { it.unitsSystem },
        repository.observeRange(startOfDay, endOfDay)
    ) { total, waterGoal, unitsSystem, logs ->
        WaterTrackerUiState(
            totalAmount = total,
            waterGoal = waterGoal,
            unitsSystem = unitsSystem,
            logs = logs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WaterTrackerUiState()
    )

    fun addWater(amountMl: Int) {
        if (amountMl <= 0) return
        viewModelScope.launch {
            repository.addWater(amountMl)
        }
    }

    fun deleteLog(log: WaterLog) {
        viewModelScope.launch {
            repository.deleteLog(log)
        }
    }

    companion object {
        fun factory(
            repository: WaterRepository,
            userDao: UserDao,
            settingsRepository: UserSettingsRepository,
            userId: String
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val (startOfDay, endOfDay) = todayRangeMillis()
                return WaterTrackerViewModel(
                    repository = repository,
                    userDao = userDao,
                    settingsRepository = settingsRepository,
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