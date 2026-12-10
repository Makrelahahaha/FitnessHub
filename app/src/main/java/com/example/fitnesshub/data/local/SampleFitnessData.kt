package com.example.fitnesshub.data.local

import com.example.fitnesshub.data.local.entity.Challenge
import com.example.fitnesshub.data.local.entity.Exercise
import com.example.fitnesshub.data.local.entity.Plan
import com.example.fitnesshub.data.local.entity.Workout
import com.example.fitnesshub.data.local.entity.WorkoutExercise
import com.example.fitnesshub.data.model.BodyPart
import com.example.fitnesshub.data.model.Equipment
import com.example.fitnesshub.data.model.WorkoutType
import com.example.fitnesshub.domain.ChallengeIds

object SampleFitnessData {

    object Ids {
        const val exSquat = "ex_barbell_squat"
        const val exBenchPress = "ex_dumbbell_bench_press"
        const val exRow = "ex_dumbbell_row"
        const val exOverheadPress = "ex_overhead_press"
        const val exRdl = "ex_romanian_deadlift"
        const val exPushUp = "ex_push_up"
        const val exPlank = "ex_plank"
        const val exBurpee = "ex_burpee"
        const val exMobilityFlow = "ex_mobility_flow"

        const val planFullBody = "plan_full_body_starter"
        const val planHiitBurn = "plan_hiit_conditioning"
        const val planYogaReset = "plan_mobility_yoga"

        const val workoutFullBodyA = "workout_full_body_a"
        const val workoutFullBodyB = "workout_full_body_b"
        const val workoutHiitExpress = "workout_hiit_express"
        const val workoutEveningYoga = "workout_evening_yoga"
    }

    val exercises: List<Exercise> = listOf(
        Exercise(
            id = Ids.exSquat,
            name = "Barbell Back Squat",
            bodyPart = BodyPart.LEGS,
            equipment = Equipment.BARBELL,
            defaultSets = 4,
            defaultReps = 8
        ),
        Exercise(
            id = Ids.exBenchPress,
            name = "Dumbbell Bench Press",
            bodyPart = BodyPart.UPPER_BODY,
            equipment = Equipment.DUMBBELL,
            defaultSets = 3,
            defaultReps = 10
        ),
        Exercise(
            id = Ids.exRow,
            name = "One-Arm Dumbbell Row",
            bodyPart = BodyPart.UPPER_BODY,
            equipment = Equipment.DUMBBELL,
            defaultSets = 3,
            defaultReps = 10
        ),
        Exercise(
            id = Ids.exOverheadPress,
            name = "Barbell Overhead Press",
            bodyPart = BodyPart.UPPER_BODY,
            equipment = Equipment.BARBELL,
            defaultSets = 3,
            defaultReps = 8
        ),
        Exercise(
            id = Ids.exRdl,
            name = "Dumbbell Romanian Deadlift",
            bodyPart = BodyPart.LEGS,
            equipment = Equipment.DUMBBELL,
            defaultSets = 3,
            defaultReps = 12
        ),
        Exercise(
            id = Ids.exPushUp,
            name = "Standard Push-Up",
            bodyPart = BodyPart.UPPER_BODY,
            equipment = Equipment.BODYWEIGHT,
            defaultSets = 3,
            defaultReps = 15
        ),
        Exercise(
            id = Ids.exPlank,
            name = "Forearm Plank",
            bodyPart = BodyPart.CORE,
            equipment = Equipment.BODYWEIGHT,
            defaultSets = 3,
            defaultReps = 45
        ),
        Exercise(
            id = Ids.exBurpee,
            name = "Bodyweight Burpee",
            bodyPart = BodyPart.FULL_BODY,
            equipment = Equipment.BODYWEIGHT,
            defaultSets = 4,
            defaultReps = 12
        ),
        Exercise(
            id = Ids.exMobilityFlow,
            name = "Cat-Cow & Thoracic Flow",
            bodyPart = BodyPart.CORE,
            equipment = Equipment.NONE,
            defaultSets = 2,
            defaultReps = 10
        )
    )

    val plans: List<Plan> = listOf(
        Plan(
            id = Ids.planFullBody,
            title = "Full Body Foundation",
            type = WorkoutType.STRENGTH,
            durationWeeks = 6,
            frequency = "3x/week"
        ),
        Plan(
            id = Ids.planHiitBurn,
            title = "Metabolic Conditioning",
            type = WorkoutType.HIIT,
            durationWeeks = 4,
            frequency = "3x/week"
        ),
        Plan(
            id = Ids.planYogaReset,
            title = "Core & Mobility Reset",
            type = WorkoutType.YOGA,
            durationWeeks = 4,
            frequency = "2-3x/week"
        )
    )

    val workouts: List<Workout> = listOf(
        Workout(
            id = Ids.workoutFullBodyA,
            planId = Ids.planFullBody,
            title = "Full Body A — Squat & Push",
            estimatedDuration = 45,
            estimatedCalories = 340,
            warmupDescription = "5 min brisk walk + dynamic hip and shoulder circles",
            cooldownDescription = "Light quad, chest, and hamstring stretching"
        ),
        Workout(
            id = Ids.workoutFullBodyB,
            planId = Ids.planFullBody,
            title = "Full Body B — Hinge & Pull",
            estimatedDuration = 45,
            estimatedCalories = 320,
            warmupDescription = "5 min rowing/marching + glute bridges",
            cooldownDescription = "Lat stretch and child's pose"
        ),
        Workout(
            id = Ids.workoutHiitExpress,
            planId = Ids.planHiitBurn,
            title = "HIIT Intervals",
            estimatedDuration = 25,
            estimatedCalories = 290,
            warmupDescription = "3 min light jog + jumping jacks",
            cooldownDescription = "Slow breathing + full-body stretch"
        ),
        Workout(
            id = Ids.workoutEveningYoga,
            planId = Ids.planYogaReset,
            title = "Mobility & Core Flow",
            estimatedDuration = 20,
            estimatedCalories = 120,
            warmupDescription = "Deep diaphragmatic breathing",
            cooldownDescription = "Savasana / gentle spinal decompression"
        )
    )

    val workoutExercises: List<WorkoutExercise> = listOf(
        WorkoutExercise(
            workoutId = Ids.workoutFullBodyA,
            exerciseId = Ids.exSquat,
            sets = 4,
            reps = 8,
            restTimeSeconds = 90
        ),
        WorkoutExercise(
            workoutId = Ids.workoutFullBodyA,
            exerciseId = Ids.exBenchPress,
            sets = 3,
            reps = 10,
            restTimeSeconds = 75
        ),
        WorkoutExercise(
            workoutId = Ids.workoutFullBodyA,
            exerciseId = Ids.exPlank,
            sets = 3,
            reps = 45,
            restTimeSeconds = 45
        ),
        WorkoutExercise(
            workoutId = Ids.workoutFullBodyB,
            exerciseId = Ids.exRdl,
            sets = 3,
            reps = 10,
            restTimeSeconds = 90
        ),
        WorkoutExercise(
            workoutId = Ids.workoutFullBodyB,
            exerciseId = Ids.exRow,
            sets = 3,
            reps = 10,
            restTimeSeconds = 75
        ),
        WorkoutExercise(
            workoutId = Ids.workoutFullBodyB,
            exerciseId = Ids.exOverheadPress,
            sets = 3,
            reps = 8,
            restTimeSeconds = 75
        ),
        WorkoutExercise(
            workoutId = Ids.workoutHiitExpress,
            exerciseId = Ids.exBurpee,
            sets = 4,
            reps = 12,
            restTimeSeconds = 45
        ),
        WorkoutExercise(
            workoutId = Ids.workoutHiitExpress,
            exerciseId = Ids.exPushUp,
            sets = 3,
            reps = 15,
            restTimeSeconds = 45
        ),
        WorkoutExercise(
            workoutId = Ids.workoutEveningYoga,
            exerciseId = Ids.exMobilityFlow,
            sets = 3,
            reps = 10,
            restTimeSeconds = 30
        )
    )

    val challenges: List<Challenge> = listOf(
        Challenge(
            id = ChallengeIds.FIRST_WORKOUT,
            title = "First workout",
            description = "Complete your first workout",
            rewardXp = 50,
            targetValue = 1
        ),
        Challenge(
            id = ChallengeIds.FIVE_WORKOUTS,
            title = "Five workouts",
            description = "Complete 5 workouts",
            rewardXp = 150,
            targetValue = 5
        ),
        Challenge(
            id = ChallengeIds.KEEP_THE_STREAK,
            title = "Keep the streak",
            description = "Stay active 7 days in a row",
            rewardXp = 250,
            targetValue = 7
        ),
        Challenge(
            id = ChallengeIds.HYDRATION_HERO,
            title = "Hydration hero",
            description = "Drink 2,500 ml of water in a single day",
            rewardXp = 75,
            targetValue = 2500
        )
    )
}