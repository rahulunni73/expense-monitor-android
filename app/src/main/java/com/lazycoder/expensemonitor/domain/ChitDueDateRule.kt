package com.lazycoder.expensemonitor.domain

import java.util.Calendar
import java.util.Date

/** How a chit fund's monthly due date repeats. FIXED_DATE mirrors Loan/EMI scheduling
 * (same day-of-month every month, via InstallmentScheduler). WEEKDAY_PATTERN covers real
 * chits that meet on a weekday position instead — e.g. "2nd Sunday of every month" —
 * where the actual calendar date shifts month to month. */
enum class ChitDueDateMode { FIXED_DATE, WEEKDAY_PATTERN }

/** Which occurrence of a weekday within a month. LAST resolves to whichever week that
 * weekday's final occurrence actually falls in a given month (the 4th or 5th) rather
 * than a fixed count, so it's always well-defined. FIRST through FOURTH are also always
 * well-defined — every month has at least four of any given weekday. */
enum class ChitWeekOfMonth { FIRST, SECOND, THIRD, FOURTH, LAST }

/** Computes a chit fund's due date for a given month when it's scheduled by weekday
 * position rather than a fixed day-of-month. */
object ChitWeekdayDueDateCalculator {
    /** @param month 0-based (Calendar.JANUARY..Calendar.DECEMBER), @param weekday
     * Calendar.SUNDAY..Calendar.SATURDAY. */
    fun dueDate(year: Int, month: Int, weekday: Int, weekOfMonth: ChitWeekOfMonth): Date {
        val calendar = Calendar.getInstance()
        calendar.clear()
        calendar.set(year, month, 1)
        while (calendar.get(Calendar.DAY_OF_WEEK) != weekday) {
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }
        val firstOccurrenceDay = calendar.get(Calendar.DAY_OF_MONTH)
        val lastDayOfMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

        val targetDay = when (weekOfMonth) {
            ChitWeekOfMonth.FIRST -> firstOccurrenceDay
            ChitWeekOfMonth.SECOND -> firstOccurrenceDay + 7
            ChitWeekOfMonth.THIRD -> firstOccurrenceDay + 14
            ChitWeekOfMonth.FOURTH -> firstOccurrenceDay + 21
            ChitWeekOfMonth.LAST -> {
                var day = firstOccurrenceDay
                while (day + 7 <= lastDayOfMonth) day += 7
                day
            }
        }
        calendar.set(Calendar.DAY_OF_MONTH, targetDay)
        return calendar.time
    }

    /** Derives which weekday + occurrence-in-month a given date already falls on — used
     * to seed sensible Week/Weekday picker defaults from whatever date the user has
     * already picked, when they switch a chit fund into weekday-pattern mode. */
    fun weekdayPatternFor(date: Date): Pair<Int, ChitWeekOfMonth> {
        val calendar = Calendar.getInstance().apply { time = date }
        val weekday = calendar.get(Calendar.DAY_OF_WEEK)
        val dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)
        val lastDayOfMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        val weekOfMonth = if (dayOfMonth + 7 > lastDayOfMonth) {
            ChitWeekOfMonth.LAST
        } else {
            when ((dayOfMonth - 1) / 7) {
                0 -> ChitWeekOfMonth.FIRST
                1 -> ChitWeekOfMonth.SECOND
                2 -> ChitWeekOfMonth.THIRD
                else -> ChitWeekOfMonth.FOURTH
            }
        }
        return weekday to weekOfMonth
    }
}
