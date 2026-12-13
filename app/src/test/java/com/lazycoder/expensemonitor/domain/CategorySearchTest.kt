package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.defaultCategories
import com.lazycoder.expensemonitor.data.local.entity.Category
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import java.util.Date
import org.junit.Assert.assertEquals
import org.junit.Test

class CategorySearchTest {

    private val oldFood = Category(
        id = "cat-food", name = "Food & Groceries", icon = "cart.fill", type = CategoryType.EXPENSE, isArchived = true
    )
    private val all = defaultCategories + oldFood

    private fun entry(id: String, name: String, categoryId: String?) = Transaction(
        id = id, title = "", amount = 1.0, category = name, type = CategoryType.EXPENSE,
        date = Date(0), categoryIcon = "", categoryId = categoryId
    )

    private val entries = listOf(
        entry("main", "Transport", "cat2-transport"),
        entry("sub", "Fuel", "cat2-transport-fuel"),
        entry("other", "Rent", "cat2-housing-rent"),
        entry("old", "Food & Groceries", null)
    )

    @Test
    fun aMainCategoryIncludesItsSubcategories() {
        val transport = all.filter { it.id == "cat2-transport" }
        assertEquals(listOf("main", "sub"), entries.inCategories(transport, all).map { it.id })
    }

    @Test
    fun oldEntriesCanStillBeFiltered() {
        val options = searchFilterOptions(all, entries, CategoryType.EXPENSE)
        assertEquals(listOf("cat-food"), options.older.map { it.id })
        assertEquals(listOf("old"), entries.inCategories(options.older, all).map { it.id })
    }

    @Test
    fun oldCategoriesWithoutEntriesAreNotOffered() {
        val options = searchFilterOptions(all, entries.filterNot { it.id == "old" }, CategoryType.EXPENSE)
        assertEquals(emptyList<Category>(), options.older)
    }
}
