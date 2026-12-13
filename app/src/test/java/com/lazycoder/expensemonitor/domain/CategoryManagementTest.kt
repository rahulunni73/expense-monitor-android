package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.CategoryIds
import com.lazycoder.expensemonitor.data.local.defaultCategories
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import java.util.Date
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryManagementTest {

    private fun category(id: String) = defaultCategories.first { it.id == id }

    private fun entry(id: String, name: String, categoryId: String?, type: CategoryType = CategoryType.EXPENSE) =
        Transaction(
            id = id, title = "", amount = 1.0, category = name, type = type,
            date = Date(0), categoryIcon = "", categoryId = categoryId
        )

    @Test
    fun expenseTabShowsEverydayThenLoansThenBorrowing() {
        val sections = manageSections(defaultCategories, CategoryType.EXPENSE)
        assertEquals(listOf("Everyday", "Loans, chits & savings", "Borrowing & lending"), sections.map { it.title })
        assertEquals(listOf(12, 7, 2), sections.map { it.categories.size })
        assertEquals(listOf(false, true, false), sections.map { it.canAdd })
    }

    @Test
    fun incomeTabShowsIncomeThenBorrowing() {
        val sections = manageSections(defaultCategories, CategoryType.INCOME)
        assertEquals(listOf(5, 2), sections.map { it.categories.size })
    }

    @Test
    fun aDeletedSubcategoryIsHiddenAndItsNameIsFreeAgain() {
        val categories = defaultCategories.map {
            if (it.id == "cat2-transport-fuel") it.copy(isArchived = true) else it
        }
        assertFalse(categories.subcategoriesOf("cat2-transport").any { it.name == "Fuel" })
        assertFalse(categories.isNameTaken("fuel", "cat2-transport", CategoryType.EXPENSE))
        assertTrue(categories.isNameTaken("bus & train", "cat2-transport", CategoryType.EXPENSE))
    }

    @Test
    fun renamingASubcategoryLeavesOldSameNamedEntriesAlone() {
        val rent = category("cat2-housing-rent")
        val changed = entriesAfterRename(
            listOf(entry("new", "Rent", rent.id), entry("old", "Rent", null)), rent, "House rent", "house.fill"
        )
        assertEquals(listOf("new"), changed.map { it.id })
    }

    @Test
    fun renamingAnIncomeCategoryAlsoRenamesItsOldEntries() {
        val salary = category("cat-salary")
        val changed = entriesAfterRename(
            listOf(entry("old", "Salary", null, CategoryType.INCOME)), salary, "Pay", "banknote.fill"
        )
        assertEquals("Pay", changed.single().category)
    }

    @Test
    fun deletingASubcategoryMovesItsEntriesToTheMainCategory() {
        val fuel = category("cat2-transport-fuel")
        val transport = category("cat2-transport")
        val moved = entriesAfterDelete(listOf(entry("a", "Fuel", fuel.id), entry("b", "Fuel", null)), fuel, transport)
        assertEquals(listOf("a"), moved.map { it.id })
        assertEquals("Transport", moved.single().category)
        assertEquals("cat2-transport", moved.single().categoryId)
    }

    @Test
    fun loanSubcategoriesAreLocked() {
        assertTrue(defaultCategories.subcategoriesOf(CategoryIds.LOANS_SAVINGS).all { it.isSystemDefined })
    }
}
