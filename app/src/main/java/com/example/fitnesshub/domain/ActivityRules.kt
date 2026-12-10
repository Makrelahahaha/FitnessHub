package com.example.fitnesshub.domain

import kotlin.math.roundToInt

/**
 * The business rules from section 8 of docs/app_spec.md, in one place so they
 * are easy to change. Pure functions and constants only — no Android or Room
 * dependencies.
 */
object ActivityRules {

    /** Workout XP = round(actual minutes × 8). Core Blast (15 min) gives 120 XP. */
    const val XP_PER_WORKOUT_MINUTE = 8

    /** +50 XP on the first water log of each day. */
    const val XP_PER_FIRST_WATER_LOG = 50

    /** The weekly chart's step goal is a constant, not configurable (section 6.11). */
    const val STEPS_GOAL = 10_000

    /**
     * Steps a day needs for it to count as active (section 8). The step
     * counter is not implemented yet, so active days are currently decided by
     * completed workouts and water logs only.
     */
    const val ACTIVE_DAY_STEP_GOAL = 5_000

    /** Workout XP for [actualMinutes]; 0 when the duration is unknown. */
    fun workoutXp(actualMinutes: Int?): Int {
        val minutes = actualMinutes ?: return 0
        return minutes * XP_PER_WORKOUT_MINUTE
    }

    /**
     * Calories burned for a workout:
     * `estimatedCalories × actualMinutes / estimatedDuration`.
     * Returns null when any input is missing; falls back to the estimated
     * calories when the estimated duration is unknown.
     */
    fun workoutCalories(
        estimatedCalories: Int?,
        estimatedDuration: Int?,
        actualMinutes: Int?
    ): Int? {
        val calories = estimatedCalories ?: return null
        val minutes = actualMinutes ?: return null
        val duration = estimatedDuration ?: return calories
        if (duration <= 0) return calories
        return (calories * minutes.toFloat() / duration).roundToInt()
    }
}