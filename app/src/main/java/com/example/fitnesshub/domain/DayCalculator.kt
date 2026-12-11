package com.example.fitnesshub.domain

import java.util.Calendar

/**
 * Calendar-day helpers. `java.time` is not available on minSdk 24 without
 * core library desugaring, so everything here is `Calendar`-based.
 */
object DayCalculator {

    private const val MILLIS_PER_DAY = 86_400_000L

    /**
     * Index of the local calendar day containing [millis] — whole days since
     * the epoch in the device's time zone. Used to group activity by day.
     */
    fun dayIndex(millis: Long): Long {
        val calendar = Calendar.getInstance().apply { timeInMillis = millis }
        val offsetMillis =
            calendar.get(Calendar.ZONE_OFFSET) + calendar.get(Calendar.DST_OFFSET)
        return Math.floorDiv(millis + offsetMillis, MILLIS_PER_DAY)
    }

    /** 00:00:00.000 of the local day containing [millis]. */
    fun startOfDayMillis(millis: Long): Long =
        zeroTime(Calendar.getInstance().apply { timeInMillis = millis })

    /** 23:59:59.999 of the local day containing [millis]. */
    fun endOfDayMillis(millis: Long): Long {
        val calendar = Calendar.getInstance().apply { timeInMillis = millis }
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        return calendar.timeInMillis
    }

    /** 00:00:00.000 of the Monday of the week containing [millis]. */
    fun startOfWeekMillis(millis: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = millis
        calendar.firstDayOfWeek = Calendar.MONDAY
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        return zeroTime(calendar)
    }

    private fun zeroTime(calendar: Calendar): Long {
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}