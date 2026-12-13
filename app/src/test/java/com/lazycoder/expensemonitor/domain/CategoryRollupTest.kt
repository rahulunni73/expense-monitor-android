package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.CategoryIds
import com.lazycoder.expensemonitor.data.local.defaultCategories
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import java.util.Date
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryRollupTest {

    private fun expense(amount: Double, name: String, categoryId: String?) = Transaction(
        id = "$name-$amount", title = "", amount = amount, category = name, type = CategoryType.EXPENSE,
        date = Date(0), categoryIcon = "", categoryId = categoryId
    )

    private val entries = listOf(
        expense(500.0, "Fuel", "cat2-transport-fuel"),
        expense(200.0, "Transport", "cat2-transport"),
        expense(900.0, "Food & Groceries", null)
    )

    private val transport = defaultCategories.first { it.id == "cat2-transport" }

    @Test
    fun subcategoriesAddUpUnderTheirMainCategory() {
        val totals = entries.totalsByMainCategory(defaultCategories)
        assertEquals(listOf("Food & Groceries", "Transport"), totals.map { it.name })

        val rolled = totals[1]
        assertEquals(700.0, rolled.amount, 0.0)
        assertEquals("car.fill", rolled.icon)
        assertEquals(listOf("Fuel", NO_SUBCATEGORY), rolled.subcategories.map { it.name })
    }

    @Test
    fun oldEntriesKeepTheirNameAndHaveNoSubcategories() {
        val old = entries.totalsByMainCategory(defaultCategories).first()
        assertTrue(old.subcategories.isEmpty())
        assertEquals(1, old.transactions.size)
    }

    @Test
    fun aBudgetCountsItsSubcategories() {
        assertEquals(700.0, entries.spentUnder(transport, defaultCategories), 0.0)
    }

    @Test
    fun summaryShowsOnlyLinesWithMoneyInThem() {
        val summary = listOf(
            expense(100.0, "Fuel", "cat2-transport-fuel"),
            expense(50.0, "Money I lent", CategoryIds.LENT)
        ).periodSummary()
        assertEquals(listOf("Spent", "Lent"), summary.lines.map { it.label })
        assertEquals(-150.0, summary.left, 0.0)
    }
}
