package com.example.fitnesshub.data.repository

import com.example.fitnesshub.data.local.dao.ChallengeDao
import com.example.fitnesshub.data.local.dao.UserDao
import com.example.fitnesshub.data.local.dao.WaterLogDao
import com.example.fitnesshub.data.local.dao.WorkoutHistoryDao
import com.example.fitnesshub.data.local.entity.UserChallenge
import com.example.fitnesshub.domain.ChallengeCatalog
import com.example.fitnesshub.domain.ChallengeMetric
import com.example.fitnesshub.domain.DailyTotals
import com.example.fitnesshub.domain.DayCalculator
import com.example.fitnesshub.domain.StreakCalculator
import kotlinx.coroutines.flow.first

/**
 * Applies the business rules from section 8 of docs/app_spec.md: XP awards,
 * streak recomputation and challenge progress. The repositories call it after
 * every activity (workout completion, water logging) and the application calls
 * [refresh] once at app start.
 */
class ProgressService(
    private val userDao: UserDao,
    private val workoutHistoryDao: WorkoutHistoryDao,
    private val waterLogDao: WaterLogDao,
    private val challengeDao: ChallengeDao,
    private val userId: String
) {

    /** Adds [delta] XP to the user, then refreshes streak and challenges. */
    suspend fun awardXp(delta: Int) {
        if (delta > 0) userDao.addXp(userId, delta)
        refresh()
    }

    /**
     * Recomputes `streak_days` from the user's active days (completed
     * workouts and water logs; steps are not implemented yet) and syncs
     * challenge progress.
     */
    suspend fun refresh() {
        val activeDays = mutableSetOf<Long>()
        workoutHistoryDao.getAllCompletedAt(userId)
            .forEach { activeDays += DayCalculator.dayIndex(it) }
        waterLogDao.getAllLoggedAt(userId)
            .forEach { activeDays += DayCalculator.dayIndex(it) }

        val streak = StreakCalculator.calculate(
            activeDayIndices = activeDays,
            todayIndex = DayCalculator.dayIndex(System.currentTimeMillis())
        )
        userDao.updateStreak(userId, streak)
        syncChallenges(streak)
    }

    /**
     * Updates `user_challenges` progress for every seeded challenge and awards
     * the challenge XP once, when the target is reached for the first time.
     */
    private suspend fun syncChallenges(streak: Int) {
        val workoutCount = workoutHistoryDao.countForUser(userId)
        val waterLogs = waterLogDao.getAllLogs(userId)
        val maxDailyWaterMl = DailyTotals.maxDayTotal(
            timestamps = waterLogs.map { it.loggedAt },
            amounts = waterLogs.map { it.amount }
        )

        challengeDao.observeForUser(userId).first().forEach { item ->
            val metric = ChallengeCatalog.metricFor(item.challenge.id)
            val progress = when (metric) {
                ChallengeMetric.WORKOUTS -> workoutCount
                ChallengeMetric.STREAK_DAYS -> streak
                ChallengeMetric.WATER_ML -> maxDailyWaterMl
            }
            val newlyCompleted =
                !item.isCompleted && progress >= item.challenge.targetValue
            if (newlyCompleted) {
                userDao.addXp(userId, item.challenge.rewardXp)
            }
            if (newlyCompleted || progress > item.progressCurrent) {
                challengeDao.upsertProgress(
                    UserChallenge(
                        userId = userId,
                        challengeId = item.challenge.id,
                        progressCurrent = progress,
                        isCompleted = item.isCompleted || newlyCompleted
                    )
                )
            }
        }
    }
}