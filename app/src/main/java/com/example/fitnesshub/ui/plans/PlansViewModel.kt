package com.example.fitnesshub.ui.plans

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fitnesshub.PlanRepository
import com.example.fitnesshub.data.local.entity.Plan
import com.example.fitnesshub.data.model.WorkoutType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.combine

data class PlansUiState(
    val plans: List<Plan> = emptyList(),
    val selectedType: WorkoutType? = null
)

class PlansViewModel(
    private val planRepository: PlanRepository
) : ViewModel() {

    private val selectedTypeFlow = MutableStateFlow<WorkoutType?>(null)

    val uiState: StateFlow<PlansUiState> = combine(
        planRepository.observeAllPlans(),
        selectedTypeFlow
    ) { allPlans, selectedType ->
        val filtered = if (selectedType == null) {
            allPlans
        } else {
            allPlans.filter { it.type == selectedType }
        }
        PlansUiState(
            plans = filtered,
            selectedType = selectedType
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PlansUiState()
    )

    fun selectType(type: WorkoutType?) {
        selectedTypeFlow.value = type
    }

    fun createPlan(
        title: String,
        type: WorkoutType,
        durationWeeks: Int? = null,
        frequency: String? = null
    ) {
        viewModelScope.launch {
            planRepository.createPlan(
                title = title,
                type = type,
                durationWeeks = durationWeeks,
                frequency = frequency
            )
        }
    }

    fun deletePlan(plan: Plan) {
        viewModelScope.launch {
            planRepository.deletePlan(plan)
        }
    }

    companion object {
        fun factory(planRepository: PlanRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PlansViewModel(planRepository) as T
                }
            }
    }
}