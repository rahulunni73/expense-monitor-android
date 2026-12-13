package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.CategoryIds
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import java.util.Date
import org.junit.Assert.assertEquals
import org.junit.Test

class PeriodSummaryTest {

    private fun entry(amount: Double, type: CategoryType, categoryId: String?) = Transaction(
        id = "$categoryId-$amount", title = "", amount = amount, category = "", type = type,
        date = Date(0), categoryIcon = "", categoryId = categoryId
    )

    private fun income(amount: Double, categoryId: String? = "cat-salary") = entry(amount, CategoryType.INCOME, categoryId)
    private fun expense(amount: Double, categoryId: String? = "cat2-groceries") = entry(amount, CategoryType.EXPENSE, categoryId)

    // The January and February examples from the redesign plan's acceptance check.
    private val january = listOf(
        income(50_000.0),
        income(10_000.0, CategoryIds.BORROWED),
        expense(10_000.0, CategoryIds.CARD_BILL),
        expense(5_000.0, CategoryIds.LENT),
        expense(3_000.0)
    )
    private val february = listOf(
        income(50_000.0),
        expense(4_000.0, CategoryIds.PAID_BACK),
        expense(200.0, CategoryIds.INTEREST_CHARGES),
        income(5_000.0, CategoryIds.GOT_BACK),
        expense(3_000.0)
    )

    @Test
    fun borrowedAndLentMoneyIsNeitherEarnedNorSpent() {
        val summary = january.periodSummary()
        assertEquals(50_000.0, summary.earned, 0.0)
        assertEquals(13_000.0, summary.spent, 0.0)
        assertEquals(5_000.0, summary.borrowAndLendNet, 0.0)
        assertEquals(42_000.0, summary.left, 0.0)
    }

    @Test
    fun interestIsSpentButPayingBackIsNot() {
        val summary = february.periodSummary()
        assertEquals(50_000.0, summary.earned, 0.0)
        assertEquals(3_200.0, summary.spent, 0.0)
        assertEquals(1_000.0, summary.borrowAndLendNet, 0.0)
        assertEquals(47_800.0, summary.left, 0.0)
    }

    @Test
    fun entriesFromBeforeTheChangeCountAsBefore() {
        val summary = listOf(expense(5_000.0, null), income(1_000.0, null)).periodSummary()
        assertEquals(5_000.0, summary.spent, 0.0)
        assertEquals(1_000.0, summary.earned, 0.0)
        assertEquals(-4_000.0, summary.left, 0.0)
    }
}
