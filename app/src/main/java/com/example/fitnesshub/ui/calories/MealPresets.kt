package com.example.fitnesshub.ui.calories

data class MealPreset(
    val name: String,
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double
)

object MealPresets {
    val items = listOf(
        MealPreset("Oatmeal with berries", calories = 380, protein = 14.0, carbs = 62.0, fat = 8.0),
        MealPreset("Chicken & rice bowl", calories = 560, protein = 46.0, carbs = 64.0, fat = 12.0),
        MealPreset("Scrambled eggs (3) & toast", calories = 420, protein = 24.0, carbs = 30.0, fat = 22.0),
        MealPreset("Greek yogurt & banana", calories = 250, protein = 18.0, carbs = 34.0, fat = 4.0),
        MealPreset("Protein shake", calories = 180, protein = 28.0, carbs = 8.0, fat = 3.0)
    )
}