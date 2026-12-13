package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.entity.Transaction
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** One bar of Home's chart. `start` is the first moment of its day or month. */
data class SpendingBar(val label: String, val start: Date, val amount: Double)

/** One bar per day, from the 1st of this month to today. */
fun List<Transaction>.everydaySpendingByDay(today: Date): List<SpendingBar> {
    val monthStart = ReportPeriod.rangeFor(ReportGranularity.MONTH, today).start
    val todayNumber = calendarAt(today).get(Calendar.DAY_OF_MONTH)
    val labelFormat = SimpleDateFormat("d MMM", Locale.US)
    return bars(from = monthStart, count = todayNumber, field = Calendar.DAY_OF_MONTH) { start, isLast ->
        if (isLast) "Today" else labelFormat.format(start)
    }
}

/** One bar per month, ending with the current month. */
fun List<Transaction>.everydaySpendingByMonth(today: Date, months: Int = 6): List<SpendingBar> {
    val firstMonth = calendarAt(ReportPeriod.rangeFor(ReportGranularity.MONTH, today).start)
        .apply { add(Calendar.MONTH, 1 - months) }
        .time
    val labelFormat = SimpleDateFormat("MMMM", Locale.US)
    return bars(from = firstMonth, count = months, field = Calendar.MONTH) { start, isLast ->
        if (isLast) "This month" else labelFormat.format(start)
    }
}

private fun List<Transaction>.bars(
    from: Date,
    count: Int,
    field: Int,
    label: (start: Date, isLast: Boolean) -> String
): List<SpendingBar> {
    val everyday = filter { it.isEverydaySpending }
    return (0 until count).map { index ->
        val start = calendarAt(from).apply { add(field, index) }.time
        val end = calendarAt(from).apply { add(field, index + 1) }.time
        SpendingBar(
            label = label(start, index == count - 1),
            start = start,
            amount = everyday.filter { it.date >= start && it.date < end }.sumOf { it.amount }
        )
    }
}

private fun calendarAt(date: Date): Calendar = Calendar.getInstance().apply { time = date }
