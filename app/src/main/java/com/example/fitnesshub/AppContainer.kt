package com.example.fitnesshub

import android.content.Context
import com.example.fitnesshub.data.local.DefaultUser
import com.example.fitnesshub.data.local.FitnessHubDatabase
import com.example.fitnesshub.data.local.dao.UserDao
import com.example.fitnesshub.data.local.dao.WaterLogDao
import com.example.fitnesshub.data.local.entity.CalorieLog
import com.example.fitnesshub.data.local.entity.User
import com.example.fitnesshub.data.local.entity.WaterLog
import com.example.fitnesshub.data.repository.UserSettingsRepository
import kotlinx.coroutines.flow.Flow

import com.example.fitnesshub.data.local.dao.CalorieLogDao
import com.example.fitnesshub.data.local.dao.ExerciseDao
import kotlinx.coroutines.flow.combine
import com.example.fitnesshub.data.local.dao.PlanDao
import com.example.fitnesshub.data.local.dao.WorkoutDao
import com.example.fitnesshub.data.local.entity.Exercise

import com.example.fitnesshub.data.local.entity.Plan

import com.example.fitnesshub.data.local.entity.Workout
import com.example.fitnesshub.data.local.entity.WorkoutExercise

import com.example.fitnesshub.data.local.relation.PlanWithWorkouts
import com.example.fitnesshub.data.local.relation.WorkoutWithExercises

import com.example.fitnesshub.data.model.WorkoutType

import kotlinx.coroutines.flow.combine


import com.example.fitnesshub.data.local.dao.ChallengeDao
import com.example.fitnesshub.data.local.dao.ScheduledWorkoutDao
import com.example.fitnesshub.data.local.dao.WorkoutHistoryDao
import com.example.fitnesshub.data.local.entity.UserChallenge
import com.example.fitnesshub.data.local.relation.ChallengeWithProgress
import com.example.fitnesshub.data.repository.ProgressService
import com.example.fitnesshub.domain.ActivityRules
import com.example.fitnesshub.domain.DayCalculator

import com.example.fitnesshub.data.local.entity.ScheduledWorkout

import com.example.fitnesshub.data.local.entity.WorkoutHistory
import com.example.fitnesshub.data.local.relation.ScheduledWorkoutWithWorkout

import com.example.fitnesshub.data.model.BodyPart
import com.example.fitnesshub.data.model.Equipment

class TrainingRepository(
    private val workoutDao: WorkoutDao,
    private val exerciseDao: ExerciseDao,
    private val scheduledWorkoutDao: ScheduledWorkoutDao,
    private val workoutHistoryDao: WorkoutHistoryDao,
    private val progressService: ProgressService,
    private val userId: String
) {
    fun observeAllWorkouts(): Flow<List<Workout>> = workoutDao.observeAll()

    fun observeWorkoutHistory(): Flow<List<WorkoutHistory>> =
        workoutHistoryDao.observeForUser(userId)

    fun observeWorkoutWithExercises(workoutId: String): Flow<WorkoutWithExercises?> =
        workoutDao.observeWithExercises(workoutId)

    fun observeAllExercises(): Flow<List<Exercise>> = exerciseDao.observeAll()

    fun searchExercises(query: String): Flow<List<Exercise>> =
        exerciseDao.search(query)

    fun observeScheduledWorkouts(): Flow<List<ScheduledWorkoutWithWorkout>> =
        scheduledWorkoutDao.observeWithWorkoutsForUser(userId)

    suspend fun addExercise(
        name: String,
        bodyPart: BodyPart,
        equipment: Equipment,
        defaultSets: Int = 3,
        defaultReps: Int = 10
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        exerciseDao.upsert(
            Exercise(
                name = cleanName,
                bodyPart = bodyPart,
                equipment = equipment,
                defaultSets = defaultSets.coerceAtLeast(1),
                defaultReps = defaultReps.coerceAtLeast(1)
            )
        )
    }

    suspend fun scheduleWorkout(
        workoutId: String,
        scheduledAt: Long = System.currentTimeMillis()
    ) {
        scheduledWorkoutDao.upsert(
            ScheduledWorkout(
                userId = userId,
                workoutId = workoutId,
                scheduledAt = scheduledAt,
                status = "planned"
            )
        )
    }

    suspend fun updateScheduledStatus(id: String, status: String) {
        scheduledWorkoutDao.updateStatus(id, status)
    }

    suspend fun deleteScheduledWorkout(item: ScheduledWorkout) {
        scheduledWorkoutDao.delete(item)
    }

    /**
     * Logs a completed workout and applies the business rules (section 8):
     * XP = round(minutes × 8), burned calories scale with the actual duration,
     * and the user's total XP, streak and challenge progress are updated.
     */
    suspend fun completeWorkout(
        workout: Workout,
        durationActual: Int? = workout.estimatedDuration,
        caloriesBurned: Int? = ActivityRules.workoutCalories(
            estimatedCalories = workout.estimatedCalories,
            estimatedDuration = workout.estimatedDuration,
            actualMinutes = durationActual
        ),
        xpEarned: Int = ActivityRules.workoutXp(durationActual)
    ) {
        workoutHistoryDao.upsert(
            WorkoutHistory(
                userId = userId,
                workoutId = workout.id,
                completedAt = System.currentTimeMillis(),
                durationActual = durationActual,
                caloriesBurned = caloriesBurned,
                xpEarned = xpEarned
            )
        )
        progressService.awardXp(xpEarned)
    }
}

data class MacroTotals(
    val protein: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0
)
class CalorieRepository(
    private val dao: CalorieLogDao,
    private val userId: String
) {
    fun observeRange(start: Long, end: Long): Flow<List<CalorieLog>> =
        dao.observeForRange(userId, start, end)

    fun observeTotalCalories(start: Long, end: Long): Flow<Int> =
        dao.observeCaloriesForRange(userId, start, end)

    fun observeMacros(
        start: Long,
        end: Long
    ): Flow<MacroTotals> = combine(
        dao.observeProteinForRange(userId, start, end),
        dao.observeCarbsForRange(userId, start, end),
        dao.observeFatForRange(userId, start, end)
    ) { protein, carbs, fat ->
        MacroTotals(
            protein = protein,
            carbs = carbs,
            fat = fat
        )
    }

    suspend fun addLog(
        mealName: String = "Meal",
        calories: Int,
        protein: Double? = null,
        carbs: Double? = null,
        fat: Double? = null,
        loggedAt: Long = System.currentTimeMillis()
    ) {
        if (calories <= 0) return
        dao.upsert(
            CalorieLog(
                userId = userId,
                mealName = mealName.trim().ifEmpty { "Meal" },
                calories = calories,
                protein = protein,
                carbs = carbs,
                fat = fat,
                loggedAt = loggedAt
            )
        )
    }

    suspend fun deleteLog(log: CalorieLog) {
        dao.delete(log)
    }
}

class WaterRepository(
    private val dao: WaterLogDao,
    private val userId: String,
    private val progressService: ProgressService
) {
    fun observeRange(start: Long, end: Long): Flow<List<WaterLog>> =
        dao.observeForRange(userId, start, end)

    fun observeAll(): Flow<List<WaterLog>> = dao.observeAll(userId)

    fun observeTotalAmount(start: Long, end: Long): Flow<Int> =
        dao.observeAmountForRange(userId, start, end)

    /**
     * Logs water and applies the business rules (section 8): the first log of
     * the day awards +50 XP; every log refreshes the streak and challenge
     * progress, because water makes the day active.
     */
    suspend fun addWater(amount: Int, loggedAt: Long = System.currentTimeMillis()) {
        if (amount <= 0) return
        val isFirstLogToday = dao.countInRange(
            userId = userId,
            start = DayCalculator.startOfDayMillis(loggedAt),
            end = DayCalculator.endOfDayMillis(loggedAt)
        ) == 0
        dao.upsert(
            WaterLog(
                userId = userId,
                amount = amount,
                loggedAt = loggedAt
            )
        )
        if (isFirstLogToday) {
            progressService.awardXp(ActivityRules.XP_PER_FIRST_WATER_LOG)
        } else {
            progressService.refresh()
        }
    }

    /** Deleting a log can end an active day, so the streak is recomputed. */
    suspend fun deleteLog(log: WaterLog) {
        dao.delete(log)
        progressService.refresh()
    }
}

class UserRepository(
    private val dao: UserDao,
    private val userId: String
) {
    fun observeUser(): Flow<User?> = dao.observeUser(userId)

    suspend fun updateProfile(
        name: String,
        weight: Double?,
        height: Double?,
        dailyCalorieGoal: Int,
        dailyWaterGoal: Int
    ) {
        val current = dao.getUser(userId) ?: return
        dao.update(
            current.copy(
                name = name.trim().ifEmpty { current.name },
                weight = weight,
                height = height,
                dailyCalorieGoal = dailyCalorieGoal,
                dailyWaterGoal = dailyWaterGoal
            )
        )
    }
}

class PlanRepository(
    private val planDao: PlanDao,
    private val workoutDao: WorkoutDao,
    private val exerciseDao: ExerciseDao
) {
    fun observeAllPlans(): Flow<List<Plan>> = planDao.observeAll()

    fun observePlansByType(type: WorkoutType): Flow<List<Plan>> =
        planDao.observeByType(type)

    fun observePlanWithWorkouts(planId: String): Flow<PlanWithWorkouts?> =
        planDao.observeWithWorkouts(planId)

    fun observeWorkoutWithExercises(workoutId: String): Flow<WorkoutWithExercises?> =
        workoutDao.observeWithExercises(workoutId)

    fun observeAllExercises(): Flow<List<Exercise>> = exerciseDao.observeAll()

    suspend fun createPlan(
        title: String,
        type: WorkoutType,
        durationWeeks: Int? = null,
        frequency: String? = null
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        planDao.upsert(
            Plan(
                title = cleanTitle,
                type = type,
                durationWeeks = durationWeeks,
                frequency = frequency?.trim()?.takeIf { it.isNotEmpty() }
            )
        )
    }

    suspend fun deletePlan(plan: Plan) {
        planDao.delete(plan)
    }

    suspend fun addWorkoutToPlan(
        planId: String,
        title: String,
        estimatedDuration: Int? = null,
        estimatedCalories: Int? = null
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        workoutDao.upsert(
            Workout(
                planId = planId,
                title = cleanTitle,
                estimatedDuration = estimatedDuration,
                estimatedCalories = estimatedCalories
            )
        )
    }

    suspend fun deleteWorkout(workout: Workout) {
        workoutDao.delete(workout)
    }

    suspend fun assignExerciseToWorkout(
        workoutId: String,
        exerciseId: String,
        sets: Int,
        reps: Int,
        restTimeSeconds: Int = 60
    ) {
        if (sets <= 0 || reps <= 0) return
        workoutDao.upsertWorkoutExercise(
            WorkoutExercise(
                workoutId = workoutId,
                exerciseId = exerciseId,
                sets = sets,
                reps = reps,
                restTimeSeconds = restTimeSeconds.coerceAtLeast(0)
            )
        )
    }
}

/**
 * Read-side repository for the Challenges & Achievements screen: challenge
 * progress plus the inputs the achievements are computed from (workout count,
 * water logs, user streak and XP).
 */
class ChallengeRepository(
    private val challengeDao: ChallengeDao,
    private val workoutHistoryDao: WorkoutHistoryDao,
    private val waterLogDao: WaterLogDao,
    private val userDao: UserDao,
    private val userId: String
) {
    fun observeChallenges(): Flow<List<ChallengeWithProgress>> =
        challengeDao.observeForUser(userId)

    fun observeWorkoutCount(): Flow<Int> =
        workoutHistoryDao.observeCountForUser(userId)

    fun observeWaterLogs(): Flow<List<WaterLog>> = waterLogDao.observeAll(userId)

    fun observeUser(): Flow<User?> = userDao.observeUser(userId)
}

class AppContainer(context: Context) {
    private val database: FitnessHubDatabase = FitnessHubDatabase.getInstance(context)

    val userRepository: UserRepository by lazy {
        UserRepository(
            dao = database.userDao(),
            userId = DefaultUser.ID
        )
    }

    val userSettingsRepository: UserSettingsRepository by lazy {
        UserSettingsRepository(
            dao = database.userSettingsDao(),
            userId = DefaultUser.ID
        )
    }

    val progressService: ProgressService by lazy {
        ProgressService(
            userDao = database.userDao(),
            workoutHistoryDao = database.workoutHistoryDao(),
            waterLogDao = database.waterLogDao(),
            challengeDao = database.challengeDao(),
            userId = DefaultUser.ID
        )
    }

    val waterRepository: WaterRepository by lazy {
        WaterRepository(
            dao = database.waterLogDao(),
            userId = DefaultUser.ID,
            progressService = progressService
        )
    }

    val challengeRepository: ChallengeRepository by lazy {
        ChallengeRepository(
            challengeDao = database.challengeDao(),
            workoutHistoryDao = database.workoutHistoryDao(),
            waterLogDao = database.waterLogDao(),
            userDao = database.userDao(),
            userId = DefaultUser.ID
        )
    }


    val calorieRepository: CalorieRepository by lazy {
        CalorieRepository(
            dao = database.calorieLogDao(),
            userId = DefaultUser.ID
        )
    }

    val planRepository: PlanRepository by lazy {
        PlanRepository(
            planDao = database.planDao(),
            workoutDao = database.workoutDao(),
            exerciseDao = database.exerciseDao()
        )
    }

    val trainingRepository: TrainingRepository by lazy {
        TrainingRepository(
            workoutDao = database.workoutDao(),
            exerciseDao = database.exerciseDao(),
            scheduledWorkoutDao = database.scheduledWorkoutDao(),
            workoutHistoryDao = database.workoutHistoryDao(),
            progressService = progressService,
            userId = DefaultUser.ID
        )
    }

}