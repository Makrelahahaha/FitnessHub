package com.example.fitnesshub.ui.profile

import kotlin.math.roundToInt

object UnitConverter {
    private const val KG_TO_LB = 2.2046226218
    private const val CM_TO_INCH = 2.54

    fun kgToLb(kg: Double): Double = kg * KG_TO_LB
    fun lbToKg(lb: Double): Double = lb / KG_TO_LB

    fun cmToInch(cm: Double): Double = cm / CM_TO_INCH
    fun inchToCm(inch: Double): Double = inch * CM_TO_INCH

    fun weightUnitLabel(unitsSystem: String): String =
        if (unitsSystem == "imperial") "lb" else "kg"

    fun heightUnitLabel(unitsSystem: String): String =
        if (unitsSystem == "imperial") "in" else "cm"

    fun formatWeightInput(weightKg: Double?, unitsSystem: String): String {
        val value = weightKg ?: return ""
        return if (unitsSystem == "imperial") {
            ((kgToLb(value) * 10.0).roundToInt() / 10.0).toString()
        } else {
            ((value * 10.0).roundToInt() / 10.0).toString()
        }
    }

    fun parseWeightToKg(input: String, unitsSystem: String): Double? {
        val parsed = input.trim().replace(',', '.').toDoubleOrNull() ?: return null
        return if (unitsSystem == "imperial") lbToKg(parsed) else parsed
    }

    fun formatHeightInput(heightCm: Double?, unitsSystem: String): String {
        val value = heightCm ?: return ""
        return if (unitsSystem == "imperial") {
            ((cmToInch(value) * 10.0).roundToInt() / 10.0).toString()
        } else {
            ((value * 10.0).roundToInt() / 10.0).toString()
        }
    }

    fun parseHeightToCm(input: String, unitsSystem: String): Double? {
        val parsed = input.trim().replace(',', '.').toDoubleOrNull() ?: return null
        return if (unitsSystem == "imperial") inchToCm(parsed) else parsed
    }
}