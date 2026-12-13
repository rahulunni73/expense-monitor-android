package com.lazycoder.expensemonitor.data

import com.lazycoder.expensemonitor.data.backup.categoriesAfterRestore
import com.lazycoder.expensemonitor.data.local.CategoryIds
import com.lazycoder.expensemonitor.data.local.defaultCategories
import com.lazycoder.expensemonitor.data.local.entity.Category
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import com.lazycoder.expensemonitor.domain.chitContributionCategoryId
import com.lazycoder.expensemonitor.domain.selectableMainCategories
import java.util.Date
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryRedesignTest {

    private val oldBackup = listOf(
        Category("cat-food", "Food & Dining", "cart.fill", CategoryType.EXPENSE, isSystemDefined = true),
        Category("custom", "Groceries", "cart.fill", CategoryType.EXPENSE),
        Category("cat-salary", "Salary", "banknote.fill", CategoryType.INCOME, isSystemDefined = true),
        Category("cat-debt-collection", "Debt Collection", "banknote.fill", CategoryType.INCOME, isSystemDefined = true)
    )

    @Test
    fun defaultIdsAreUniqueAndEveryParentExists() {
        val ids = defaultCategories.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(defaultCategories.mapNotNull { it.parentId }.all { it in ids })
    }

    @Test
    fun handPickedExpenseCategoriesAreTheThirteenMainOnes() {
        val mains = defaultCategories.selectableMainCategories(CategoryType.EXPENSE)
        assertEquals(13, mains.size)
        assertFalse(mains.any { it.id == CategoryIds.BORROW_LEND })
    }

    @Test
    fun restoringAnOldBackupArchivesItsExpenseCategoriesAndAddsTheNewOnes() {
        val result = categoriesAfterRestore(oldBackup).associateBy { it.id }
        assertTrue(result.getValue("cat-food").isArchived)
        assertTrue(result.getValue("custom").isArchived)
        assertTrue(result.getValue("cat-debt-collection").isArchived)
        assertFalse(result.getValue("cat-salary").isArchived)
        assertFalse(result.getValue(CategoryIds.LOAN_EMI).isArchived)
    }

    @Test
    fun restoringANewBackupKeepsADeletedSuggestionDeleted() {
        val backup = defaultCategories.map { if (it.id == "cat2-transport-fuel") it.copy(isArchived = true) else it }
        val result = categoriesAfterRestore(backup)
        assertEquals(backup.size, result.size)
        assertTrue(result.first { it.id == "cat2-transport-fuel" }.isArchived)
    }

    @Test
    fun chitContributionsBecomeRepaymentsOnlyAfterThePayoutMonth() {
        val chit = ChitFund(
            id = "c", name = "Chit", monthlyContribution = 1000.0, chitValue = 10000.0,
            startDate = Date(0), numberOfMonths = 10, payoutMonth = 7
        )
        assertEquals(CategoryIds.CHIT_SAVINGS, chitContributionCategoryId(chit, 7))
        assertEquals(CategoryIds.CHIT_REPAYMENT, chitContributionCategoryId(chit, 8))
        assertEquals(CategoryIds.CHIT_SAVINGS, chitContributionCategoryId(chit.copy(payoutMonth = null), 8))
    }
}
