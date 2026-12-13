package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.CategoryIds
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import java.util.Calendar
import java.util.Date
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EverydaySpendingTest {

    private fun at(month: Int, day: Int, hour: Int = 12, year: Int = 2026): Date =
        Calendar.getInstance().apply { clear(); set(year, month, day, hour, 0) }.time

    private fun expense(
        amount: Double,
        date: Date,
        categoryId: String? = "cat2-groceries",
        loanId: String? = null,
        chitFundId: String? = null
    ) = Transaction(
        id = "$date-$amount-$categoryId", title = "", amount = amount, category = "", type = CategoryType.EXPENSE,
        date = date, categoryIcon = "", categoryId = categoryId, linkedLoanId = loanId, linkedChitFundId = chitFundId
    )

    private val today = at(Calendar.DECEMBER, 13)

    @Test
    fun scheduledPaymentsAndLentMoneyAreLeftOut() {
        val pace = listOf(
            expense(300.0, today),
            expense(12_000.0, today, CategoryIds.LOAN_EMI),
            expense(9_000.0, today, CategoryIds.CARD_BILL),
            expense(5_000.0, today, CategoryIds.CHIT_SAVINGS),
            expense(5_000.0, today, CategoryIds.CHIT_REPAYMENT),
            expense(7_000.0, today, categoryId = null, loanId = "loan"),
            expense(6_000.0, today, categoryId = null, chitFundId = "chit"),
            expense(2_000.0, today, CategoryIds.LENT)
        ).spendingPace(today)
        assertEquals(300.0, pace.spent, 0.0)
    }

    @Test
    fun paceIsComparedWithTheSameDayOfEarlierMonths() {
        val pace = listOf(
            expense(100.0, at(Calendar.DECEMBER, 1)),
            expense(500.0, at(Calendar.DECEMBER, 13)),
            expense(200.0, at(Calendar.NOVEMBER, 2)),
            expense(900.0, at(Calendar.NOVEMBER, 30)),
            expense(400.0, at(Calendar.OCTOBER, 5)),
            expense(100.0, at(Calendar.OCTOBER, 31))
        ).spendingPace(today)

        assertEquals(13, pace.soFar.size)
        assertEquals(100.0, pace.soFar[11], 0.0)
        assertEquals(600.0, pace.spent, 0.0)
        assertEquals(31, pace.usual.size)
        assertEquals(300.0, pace.usual[12], 0.0)
        assertEquals(800.0, pace.usual.last(), 0.0)
        assertEquals(300.0, pace.aboveUsual!!, 0.0)
        assertFalse(pace.isAboutUsual)
    }

    @Test
    fun monthsStartedLateOrTooLongAgoAreNotUsual() {
        val pace = listOf(
            expense(100.0, at(Calendar.DECEMBER, 3)),
            expense(700.0, at(Calendar.NOVEMBER, 20)),
            expense(700.0, at(Calendar.MAY, 2))
        ).spendingPace(today)
        assertTrue(pace.usual.isEmpty())
        assertNull(pace.aboveUsual)
        assertFalse(pace.isAboutUsual)
    }

    @Test
    fun usualMonthsCrossTheYearAndShorterMonthsKeepTheirTotal() {
        val pace = listOf(
            expense(100.0, at(Calendar.DECEMBER, 1, year = 2025)),
            expense(50.0, at(Calendar.DECEMBER, 31, year = 2025))
        ).spendingPace(at(Calendar.FEBRUARY, 10))
        assertEquals(28, pace.usual.size)
        assertEquals(150.0, pace.usual.last(), 0.0)
        assertEquals(0.0, pace.spent, 0.0)
    }

    @Test
    fun aSmallDifferenceIsAboutUsual() {
        fun pace(amount: Double) =
            listOf(expense(amount, today), expense(1_000.0, at(Calendar.NOVEMBER, 1))).spendingPace(today)
        assertTrue(pace(1_040.0).isAboutUsual)
        assertFalse(pace(1_100.0).isAboutUsual)
        assertFalse(pace(900.0).isAboutUsual)
    }

    @Test
    fun daysRunFromTheFirstToToday() {
        val bars = listOf(
            expense(100.0, at(Calendar.DECEMBER, 1, hour = 0)),
            expense(40.0, at(Calendar.DECEMBER, 12, hour = 23)),
            expense(60.0, at(Calendar.DECEMBER, 13, hour = 0)),
            expense(999.0, at(Calendar.DECEMBER, 14, hour = 0)),
            expense(999.0, at(Calendar.NOVEMBER, 30, hour = 23))
        ).everydaySpendingByDay(today)

        assertEquals(13, bars.size)
        assertEquals("1 Dec", bars.first().label)
        assertEquals("Today", bars.last().label)
        assertEquals(listOf(100.0, 40.0, 60.0), bars.map { it.amount }.filter { it > 0 })
    }

    @Test
    fun monthsCrossTheYear() {
        val bars = listOf(
            expense(10.0, at(Calendar.AUGUST, 31, year = 2025)),
            expense(20.0, at(Calendar.SEPTEMBER, 1, year = 2025)),
            expense(30.0, at(Calendar.DECEMBER, 31, hour = 23, year = 2025)),
            expense(40.0, at(Calendar.FEBRUARY, 28))
        ).everydaySpendingByMonth(at(Calendar.FEBRUARY, 28))

        assertEquals(listOf("September", "October", "November", "December", "January", "This month"), bars.map { it.label })
        assertEquals(listOf(20.0, 0.0, 0.0, 30.0, 0.0, 40.0), bars.map { it.amount })
    }

    @Test
    fun daysAwayCountsCalendarDays() {
        fun due(date: Date) = NextPayment("EMI", 1.0, date).daysAway(at(Calendar.DECEMBER, 13, hour = 23))
        assertEquals(0, due(at(Calendar.DECEMBER, 13, hour = 0)))
        assertEquals(1, due(at(Calendar.DECEMBER, 14, hour = 0)))
        assertEquals(-2, due(at(Calendar.DECEMBER, 11)))
    }
}
