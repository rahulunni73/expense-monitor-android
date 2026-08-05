package com.lazycoder.expensemonitor.domain

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class ReportGranularity { WEEK, MONTH, YEAR, CUSTOM }

data class ReportPeriodRange(
    val start: Date,
    val endExclusive: Date,
    val label: String,
    val previousAnchor: Date,
    val nextAnchor: Date,
    val previousStart: Date,
    val previousEndExclusive: Date
)

/** Stateless period-range calculator for Reports — mirrors InstallmentScheduler's shape.
 * Always computes using Locale.US's week-start convention (Sunday), the same reason
 * CurrencyFormatter pins Locale.US: consistent behavior independent of the device's
 * region setting. */
object ReportPeriod {

    fun rangeFor(granularity: ReportGranularity, anchor: Date): ReportPeriodRange {
        val start = startOf(granularity, anchor)
        val nextAnchor = stepped(granularity, start, 1)
        val end = startOf(granularity, nextAnchor)
        val previousAnchor = stepped(granularity, start, -1)
        val previousStart = startOf(granularity, previousAnchor)
        return ReportPeriodRange(
            start = start,
            endExclusive = end,
            label = label(granularity, start),
            previousAnchor = previousAnchor,
            nextAnchor = nextAnchor,
            previousStart = previousStart,
            previousEndExclusive = start
        )
    }

    /** Custom mode has no calendar-field stepping to anchor off — the range is exactly
     * whatever the user picked. `previousStart`/`previousEndExclusive` are an
     * equal-duration window immediately before it, used only for the "vs. previous
     * period" comparison text; `previousAnchor`/`nextAnchor` are unused in Custom mode
     * (there's no prev/next navigation for an arbitrary picked range) but still filled
     * with sensible values to keep the shared data class meaningful. */
    fun rangeForCustom(startDate: Date, endDateInclusive: Date): ReportPeriodRange {
        val start = startOfCalendarDay(startDate)
        val endExclusive = calendarFor(startOfCalendarDay(endDateInclusive)).apply { add(Calendar.DAY_OF_MONTH, 1) }.time
        val durationMillis = endExclusive.time - start.time
        val previousEndExclusive = start
        val previousStart = Date(start.time - durationMillis)
        return ReportPeriodRange(
            start = start,
            endExclusive = endExclusive,
            label = customLabel(start, endDateInclusive),
            previousAnchor = previousStart,
            nextAnchor = endExclusive,
            previousStart = previousStart,
            previousEndExclusive = previousEndExclusive
        )
    }

    private fun startOf(granularity: ReportGranularity, anchor: Date): Date {
        val calendar = calendarFor(anchor)
        when (granularity) {
            ReportGranularity.WEEK -> calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
            ReportGranularity.MONTH -> calendar.set(Calendar.DAY_OF_MONTH, 1)
            ReportGranularity.YEAR -> calendar.set(Calendar.DAY_OF_YEAR, 1)
            ReportGranularity.CUSTOM -> Unit // never called for Custom — ReportsViewModel routes to rangeForCustom instead
        }
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.time
    }

    private fun stepped(granularity: ReportGranularity, from: Date, amount: Int): Date {
        val field = when (granularity) {
            ReportGranularity.WEEK -> Calendar.WEEK_OF_YEAR
            ReportGranularity.MONTH -> Calendar.MONTH
            ReportGranularity.YEAR -> Calendar.YEAR
            ReportGranularity.CUSTOM -> Calendar.DAY_OF_MONTH // never called for Custom
        }
        return calendarFor(from).apply { add(field, amount) }.time
    }

    private fun label(granularity: ReportGranularity, start: Date): String = when (granularity) {
        ReportGranularity.WEEK -> {
            val end = calendarFor(start).apply { add(Calendar.DAY_OF_MONTH, 6) }.time
            val sameMonth = calendarFor(start).get(Calendar.MONTH) == calendarFor(end).get(Calendar.MONTH)
            val startFormat = if (sameMonth) SimpleDateFormat("d", Locale.US) else SimpleDateFormat("d MMM", Locale.US)
            val endFormat = SimpleDateFormat("d MMM yyyy", Locale.US)
            "${startFormat.format(start)} – ${endFormat.format(end)}"
        }
        ReportGranularity.MONTH -> SimpleDateFormat("MMMM yyyy", Locale.US).format(start)
        ReportGranularity.YEAR -> SimpleDateFormat("yyyy", Locale.US).format(start)
        ReportGranularity.CUSTOM -> "Custom" // never called for Custom
    }

    private fun customLabel(start: Date, endInclusive: Date): String {
        val format = SimpleDateFormat("d MMM yyyy", Locale.US)
        return "${format.format(start)} – ${format.format(endInclusive)}"
    }

    private fun startOfCalendarDay(date: Date): Date {
        val calendar = calendarFor(date)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.time
    }

    private fun calendarFor(date: Date): Calendar = Calendar.getInstance(Locale.US).apply { time = date }
}
