package com.example.fitnesshub.domain

/**
 * Streak rule (section 8 of docs/app_spec.md): `streakDays` is the number of
 * consecutive active days ending today, or ending yesterday when today has no
 * activity yet. A day is active when the user completed a workout, logged
 * water, or reached [ActivityRules.ACTIVE_DAY_STEP_GOAL] steps (steps are not
 * implemented yet, so the caller passes workout and water days only).
 */
object StreakCalculator {

    fun calculate(activeDayIndices: Set<Long>, todayIndex: Long): Int {
        val anchor = when {
            activeDayIndices.contains(todayIndex) -> todayIndex
            activeDayIndices.contains(todayIndex - 1) -> todayIndex - 1
            else -> return 0
        }
        var streak = 0
        var day = anchor
        while (activeDayIndices.contains(day)) {
            streak++
            day--
        }
        return streak
    }
}