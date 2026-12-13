package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.CategoryIds
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import java.util.Calendar
import java.util.Date
import kotlin.math.abs

private val scheduledPaymentIds = setOf(
    CategoryIds.LOAN_EMI, CategoryIds.CARD_BILL, CategoryIds.CHIT_SAVINGS, CategoryIds.CHIT_REPAYMENT
)

/** Spending without loan, card and chit payments, whose size and date are already fixed. */
val Transaction.isEverydaySpending: Boolean
    get() = isSpending && linkedLoanId == null && linkedChitFundId == null && categoryId !in scheduledPaymentIds

/** Everyday spending added up day by day, next to how it adds up in a usual month. */
data class SpendingPace(
    /** The running total for each day from the 1st to today. */
    val soFar: List<Double> = listOf(0.0),
    /** The average running total for every day of the month; empty without earlier months. */
    val usual: List<Double> = emptyList(),
    val daysInMonth: Int = 31
) {
    val today: Int get() = soFar.size
    val spent: Double get() = soFar.last()

    /** How far above (or below) usual today is, or null when there is nothing to compare with. */
    val aboveUsual: Double? get() = usual.getOrNull(today - 1)?.let { spent - it }

    /** Within 5%, calling the month higher or lower would make too much of it. */
    val isAboutUsual: Boolean get() = aboveUsual?.let { abs(it) <= usual[today - 1] * 0.05 } ?: false
}

fun List<Transaction>.spendingPace(today: Date, earlierMonths: Int = 6): SpendingPace {
    val calendar = Calendar.getInstance()
    fun monthOf(date: Date): Int {
        calendar.time = date
        return calendar.get(Calendar.YEAR) * 12 + calendar.get(Calendar.MONTH)
    }
    fun dayOf(date: Date): Int {
        calendar.time = date
        return calendar.get(Calendar.DAY_OF_MONTH)
    }

    val thisMonth = monthOf(today)
    val todayDay = dayOf(today)
    val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    val byMonth = filter { it.isEverydaySpending }.groupBy { monthOf(it.date) }

    // Anything dated after the last day counts on it, so the line ends at the month's total.
    fun runningTotal(entries: List<Transaction>, days: Int): List<Double> {
        val perDay = DoubleArray(days)
        entries.forEach { perDay[dayOf(it.date).coerceAtMost(days) - 1] += it.amount }
        return perDay.toList().runningReduce { total, amount -> total + amount }
    }

    // A month that was started late or never filled in would make the usual look too low.
    val earlier = (1..earlierMonths)
        .mapNotNull { byMonth[thisMonth - it] }
        .filter { entries -> entries.any { dayOf(it.date) <= 7 } }
        .map { runningTotal(it, daysInMonth) }

    return SpendingPace(
        soFar = runningTotal(byMonth[thisMonth].orEmpty(), todayDay),
        usual = if (earlier.isEmpty()) emptyList() else List(daysInMonth) { day -> earlier.sumOf { it[day] } / earlier.size },
        daysInMonth = daysInMonth
    )
}
