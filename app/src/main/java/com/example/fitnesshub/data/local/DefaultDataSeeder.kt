package com.example.fitnesshub.data.local

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Inserts a development user, its settings and the sample content from
 * [SampleFitnessData] the first time the database is created.
 *
 * On every open it also backfills: challenges are inserted with
 * `INSERT OR IGNORE`, and each sample-content table is seeded only while it
 * is empty, so installs whose database predates the sample content still get
 * it without overwriting or resurrecting user-made data.
 */
object DefaultDataSeeder : RoomDatabase.Callback() {

    const val DEFAULT_USER_ID = DefaultUser.ID

    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)

        val now = System.currentTimeMillis()

        db.execSQL(
            """
            INSERT INTO users (
                id, name, weight, height, daily_calorie_goal, daily_water_goal,
                streak_days, total_xp, created_at
            ) VALUES (?, ?, NULL, NULL, 2000, 2500, 0, 0, ?)
            """.trimIndent(),
            arrayOf<Any?>(DEFAULT_USER_ID, "Athlete", now)
        )

        db.execSQL(
            """
            INSERT INTO user_settings (
                user_id, language, font_size, units_system,
                training_reminders, water_reminders
            ) VALUES (?, 'en', 'medium', 'metric', 1, 1)
            """.trimIndent(),
            arrayOf<Any?>(DEFAULT_USER_ID)
        )

        seedSampleContent(db)
    }

    override fun onOpen(db: SupportSQLiteDatabase) {
        super.onOpen(db)
        seedSampleContent(db)
    }

    private fun seedSampleContent(db: SupportSQLiteDatabase) {
        if (isEmpty(db, "exercises")) {
            seedExercises(db)
        }
        if (isEmpty(db, "plans")) {
            seedPlans(db)
        }
        if (isEmpty(db, "workouts")) {
            seedWorkouts(db)
        }
        if (isEmpty(db, "workout_exercises")) {
            seedWorkoutExercises(db)
        }
        SampleFitnessData.challenges.forEach { challenge -> insertChallenge(db, challenge) }
    }

    private fun isEmpty(db: SupportSQLiteDatabase, table: String): Boolean =
        db.query("SELECT COUNT(*) FROM $table").use { cursor ->
            cursor.moveToFirst() && cursor.getLong(0) == 0L
        }

    private fun seedExercises(db: SupportSQLiteDatabase) {
        SampleFitnessData.exercises.forEach { exercise ->
            db.execSQL(
                """
                INSERT INTO exercises (
                    id, name, body_part, equipment, default_sets, default_reps
                ) VALUES (?, ?, ?, ?, ?, ?)
                """.trimIndent(),
                arrayOf<Any?>(
                    exercise.id,
                    exercise.name,
                    exercise.bodyPart.name,
                    exercise.equipment.name,
                    exercise.defaultSets,
                    exercise.defaultReps
                )
            )
        }
    }

    private fun seedPlans(db: SupportSQLiteDatabase) {
        SampleFitnessData.plans.forEach { plan ->
            db.execSQL(
                """
                INSERT INTO plans (
                    id, title, type, duration_weeks, frequency
                ) VALUES (?, ?, ?, ?, ?)
                """.trimIndent(),
                arrayOf<Any?>(
                    plan.id,
                    plan.title,
                    plan.type.name,
                    plan.durationWeeks,
                    plan.frequency
                )
            )
        }
    }

    private fun seedWorkouts(db: SupportSQLiteDatabase) {
        val existingPlanIds = queryIds(db, "plans")
        SampleFitnessData.workouts.forEach { workout ->
            // The plan FK only resolves when the referenced plan actually exists.
            // On installs that already have their own plans the sample plans were
            // not seeded, so detach the workout (plan_id is nullable, FK is SET_NULL)
            // instead of violating the constraint.
            val planId = workout.planId?.takeIf { it in existingPlanIds }
            db.execSQL(
                """
                INSERT INTO workouts (
                    id, plan_id, title, estimated_duration, estimated_calories,
                    warmup_description, cooldown_description
                ) VALUES (?, ?, ?, ?, ?, ?, ?)
                """.trimIndent(),
                arrayOf<Any?>(
                    workout.id,
                    planId,
                    workout.title,
                    workout.estimatedDuration,
                    workout.estimatedCalories,
                    workout.warmupDescription,
                    workout.cooldownDescription
                )
            )
        }
    }

    private fun queryIds(db: SupportSQLiteDatabase, table: String): Set<String> =
        db.query("SELECT id FROM $table").use { cursor ->
            val ids = mutableSetOf<String>()
            while (cursor.moveToNext()) {
                ids.add(cursor.getString(0))
            }
            ids
        }

    private fun seedWorkoutExercises(db: SupportSQLiteDatabase) {
        val existingWorkoutIds = queryIds(db, "workouts")
        val existingExerciseIds = queryIds(db, "exercises")
        SampleFitnessData.workoutExercises.forEach { item ->
            // Skip rows whose parents weren't seeded (defensive against partial
            // states so the FK cascade targets always exist).
            if (item.workoutId !in existingWorkoutIds || item.exerciseId !in existingExerciseIds) {
                return@forEach
            }
            db.execSQL(
                """
                INSERT INTO workout_exercises (
                    workout_id, exercise_id, sets, reps, rest_time_seconds
                ) VALUES (?, ?, ?, ?, ?)
                """.trimIndent(),
                arrayOf<Any?>(
                    item.workoutId,
                    item.exerciseId,
                    item.sets,
                    item.reps,
                    item.restTimeSeconds
                )
            )
        }
    }

    private fun insertChallenge(db: SupportSQLiteDatabase, challenge: com.example.fitnesshub.data.local.entity.Challenge) {
        db.execSQL(
            """
            INSERT OR IGNORE INTO challenges (
                id, title, description, reward_xp, target_value
            ) VALUES (?, ?, ?, ?, ?)
            """.trimIndent(),
            arrayOf<Any?>(
                challenge.id,
                challenge.title,
                challenge.description,
                challenge.rewardXp,
                challenge.targetValue
            )
        )
    }
}