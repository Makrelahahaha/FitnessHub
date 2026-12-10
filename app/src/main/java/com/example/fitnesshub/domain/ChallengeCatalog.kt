package com.example.fitnesshub.domain

/**
 * The `challenges` table has no metric column, so each seeded challenge is
 * identified by its stable [ChallengeIds] id and mapped to a
 * [ChallengeMetric] here. Progress for a metric is computed in
 * `ProgressService.syncChallenges`.
 */
object ChallengeIds {
    const val FIRST_WORKOUT = "challenge_first_workout"
    const val FIVE_WORKOUTS = "challenge_five_workouts"
    const val KEEP_THE_STREAK = "challenge_keep_the_streak"
    const val HYDRATION_HERO = "challenge_hydration_hero"
}

enum class ChallengeMetric {
    /** Total completed workouts (lifetime). */
    WORKOUTS,

    /** Current streak in days. */
    STREAK_DAYS,

    /** Highest single-day water total in ml. */
    WATER_ML
}

object ChallengeCatalog {

    fun metricFor(challengeId: String): ChallengeMetric = when (challengeId) {
        ChallengeIds.FIRST_WORKOUT,
        ChallengeIds.FIVE_WORKOUTS -> ChallengeMetric.WORKOUTS
        ChallengeIds.KEEP_THE_STREAK -> ChallengeMetric.STREAK_DAYS
        ChallengeIds.HYDRATION_HERO -> ChallengeMetric.WATER_ML
        else -> ChallengeMetric.WORKOUTS
    }

    fun subtitleFor(challengeId: String): String = when (challengeId) {
        ChallengeIds.FIRST_WORKOUT -> "Complete your first workout"
        ChallengeIds.FIVE_WORKOUTS -> "Complete 5 workouts"
        ChallengeIds.KEEP_THE_STREAK -> "7 consecutive active days"
        ChallengeIds.HYDRATION_HERO -> "Drink 2,500 ml in a single day"
        else -> "Complete the challenge"
    }

    fun progressLabel(metric: ChallengeMetric, current: Int, target: Int): String =
        when (metric) {
            ChallengeMetric.WORKOUTS -> "$current / $target workouts"
            ChallengeMetric.STREAK_DAYS -> "$current / $target days"
            ChallengeMetric.WATER_ML -> "$current ml / $target ml"
        }
}