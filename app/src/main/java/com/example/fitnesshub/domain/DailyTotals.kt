package com.example.fitnesshub.domain

/** Groups activity by local calendar day. Pure helpers shared by the streak,
 * challenge and achievement code. */
object DailyTotals {

    /** Sum of [amounts] per day index; [timestamps] and [amounts] must be
     * aligned (same size, same order). */
    fun sumByDay(timestamps: List<Long>, amounts: List<Int>): Map<Long, Int> {
        if (timestamps.size != amounts.size) return emptyMap()
        val totals = HashMap<Long, Int>()
        timestamps.forEachIndexed { index, timestamp ->
            val day = DayCalculator.dayIndex(timestamp)
            totals[day] = (totals[day] ?: 0) + amounts[index]
        }
        return totals
    }

    /** The highest single-day total; 0 when there is no activity. */
    fun maxDayTotal(timestamps: List<Long>, amounts: List<Int>): Int =
        sumByDay(timestamps, amounts).values.maxOrNull() ?: 0
}