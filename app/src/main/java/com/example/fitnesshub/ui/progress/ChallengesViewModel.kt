package com.example.fitnesshub.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fitnesshub.ChallengeRepository
import com.example.fitnesshub.domain.ChallengeCatalog
import com.example.fitnesshub.domain.ChallengeMetric
import com.example.fitnesshub.domain.DailyTotals
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ChallengeRow(
    val title: String,
    val subtitle: String,
    val rewardXp: Int,
    val targetValue: Int,
    val progressCurrent: Int,
    val isCompleted: Boolean,
    val metric: ChallengeMetric
)

data class AchievementRow(
    val title: String,
    val description: String,
    val earned: Boolean
)

data class ChallengesUiState(
    val userName: String = "Athlete",
    val streakDays: Int = 0,
    val challenges: List<ChallengeRow> = emptyList(),
    val achievements: List<AchievementRow> = emptyList()
) {
    val inProgressCount: Int get() = challenges.count { !it.isCompleted }
    val earnedAchievementCount: Int get() = achievements.count { it.earned }
}

class ChallengesViewModel(
    challengeRepository: ChallengeRepository
) : ViewModel() {

    val uiState: StateFlow<ChallengesUiState> = combine(
        challengeRepository.observeChallenges(),
        challengeRepository.observeUser(),
        challengeRepository.observeWorkoutCount(),
        challengeRepository.observeWaterLogs()
    ) { challengeItems, user, workoutCount, waterLogs ->
        val challenges = challengeItems.map { item ->
            ChallengeRow(
                title = item.challenge.title,
                subtitle = ChallengeCatalog.subtitleFor(item.challenge.id),
                rewardXp = item.challenge.rewardXp,
                targetValue = item.challenge.targetValue,
                progressCurrent = item.progressCurrent,
                isCompleted = item.isCompleted,
                metric = ChallengeCatalog.metricFor(item.challenge.id)
            )
        }
        val streak = user?.streakDays ?: 0
        val totalXp = user?.totalXp ?: 0
        val maxDailyWaterMl = DailyTotals.maxDayTotal(
            timestamps = waterLogs.map { it.loggedAt },
            amounts = waterLogs.map { it.amount }
        )

        // Achievements are computed from existing data — there are no
        // achievement tables (section 5 has 13 entities only).
        val achievements = listOf(
            AchievementRow(
                title = "First workout",
                description = "Complete 1 workout",
                earned = workoutCount >= 1
            ),
            AchievementRow(
                title = "On a roll",
                description = "Complete 5 workouts",
                earned = workoutCount >= 5
            ),
            AchievementRow(
                title = "Week warrior",
                description = "Stay active for 7 days in a row",
                earned = streak >= 7
            ),
            AchievementRow(
                title = "Hydration hero",
                description = "Drink 2,500 ml in a single day",
                earned = maxDailyWaterMl >= 2500
            ),
            AchievementRow(
                title = "Century club",
                description = "Earn 500 XP in total",
                earned = totalXp >= 500
            )
        )

        ChallengesUiState(
            userName = user?.name ?: "Athlete",
            streakDays = streak,
            challenges = challenges,
            achievements = achievements
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ChallengesUiState()
    )

    companion object {
        fun factory(repository: ChallengeRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ChallengesViewModel(repository) as T
                }
            }
    }
}