package com.example.fitnesshub.data.local

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Inserts a development user, settings, sample plans, workouts, and exercises
 * the first time the database is created.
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

        SampleFitnessData.workouts.forEach { workout ->
            db.execSQL(
                """
                INSERT INTO workouts (
                    id, plan_id, title, estimated_duration, estimated_calories,
                    warmup_description, cooldown_description
                ) VALUES (?, ?, ?, ?, ?, ?, ?)
                """.trimIndent(),
                arrayOf<Any?>(
                    workout.id,
                    workout.planId,
                    workout.title,
                    workout.estimatedDuration,
                    workout.estimatedCalories,
                    workout.warmupDescription,
                    workout.cooldownDescription
                )
            )
        }

        SampleFitnessData.workoutExercises.forEach { item ->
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
}