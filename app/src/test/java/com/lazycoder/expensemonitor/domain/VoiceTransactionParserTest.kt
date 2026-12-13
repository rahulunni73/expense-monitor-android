package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.CategoryIds
import com.lazycoder.expensemonitor.data.local.defaultCategories
import com.lazycoder.expensemonitor.data.local.entity.Category
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VoiceTransactionParserTest {

    private val categories = defaultCategories

    private fun categoryIdFor(transcript: String, list: List<Category> = categories) =
        VoiceTransactionParser.parse(transcript, list).category?.id

    @Test
    fun `expense with amount and food category`() {
        val result = VoiceTransactionParser.parse("Spent 500 on groceries", categories)
        assertEquals(500.0, result.amount)
        assertEquals(CategoryType.EXPENSE, result.type)
        assertEquals("cat2-groceries", result.category?.id)
        assertEquals("Spent on groceries", result.note)
    }

    @Test
    fun `income keyword resolves salary category`() {
        val result = VoiceTransactionParser.parse("Received 15000 salary", categories)
        assertEquals(15000.0, result.amount)
        assertEquals(CategoryType.INCOME, result.type)
        assertEquals("cat-salary", result.category?.id)
    }

    @Test
    fun `currency words are stripped without mangling substrings`() {
        val result = VoiceTransactionParser.parse("Paid 1200 rupees for uber", categories)
        assertEquals(1200.0, result.amount)
        assertEquals("cat2-transport-auto-cab", result.category?.id)
        assertEquals("Paid for uber", result.note)
    }

    @Test
    fun `no amount in transcript yields null amount`() {
        val result = VoiceTransactionParser.parse("Bought lunch", categories)
        assertNull(result.amount)
    }

    @Test
    fun `no keyword defaults to expense`() {
        val result = VoiceTransactionParser.parse("200 lunch", categories)
        assertEquals(CategoryType.EXPENSE, result.type)
    }

    @Test
    fun `unmatched category is left unset`() {
        val result = VoiceTransactionParser.parse("Spent 300 on something random", categories)
        assertNull(result.category)
    }

    @Test
    fun `word boundary matching does not mangle substrings like purse`() {
        val result = VoiceTransactionParser.parse("Spent 400 on a new purse", categories)
        assertEquals("Spent on a new purse", result.note)
    }

    @Test
    fun `a specific word picks the subcategory`() {
        assertEquals("cat2-transport-fuel", categoryIdFor("Paid 500 for petrol"))
        assertEquals("cat2-eating-out-meals", categoryIdFor("200 lunch"))
        assertEquals("cat2-utilities-electricity", categoryIdFor("Paid 900 electricity bill"))
    }

    @Test
    fun `the longest phrase wins`() {
        assertEquals(CategoryIds.INSURANCE, categoryIdFor("Paid 5000 health insurance"))
        assertEquals(CategoryIds.CARD_BILL, categoryIdFor("Paid 10000 credit card bill"))
    }

    @Test
    fun `borrowing and lending is never picked by voice`() {
        assertNull(categoryIdFor("500 money I lent"))
    }

    @Test
    fun `a subcategory the user added is matched by any word of its name`() {
        val own = Category(
            id = "own", name = "Pet food", icon = "cart.fill", type = CategoryType.EXPENSE, parentId = "cat2-groceries"
        )
        assertEquals("own", categoryIdFor("Spent 300 for the pet", categories + own))
    }

    @Test
    fun `deleted subcategories are not picked`() {
        val list = categories.map { if (it.id == "cat2-transport-fuel") it.copy(isArchived = true) else it }
        assertNull(categoryIdFor("Paid 500 for petrol", list.filterNot { it.isArchived }))
    }
}
