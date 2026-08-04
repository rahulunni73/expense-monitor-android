package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.entity.Category
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VoiceTransactionParserTest {

    private val categories = listOf(
        Category(id = "cat-food", name = "Food & Dining", icon = "fork.knife", type = CategoryType.EXPENSE),
        Category(id = "cat-transport", name = "Transportation", icon = "car.fill", type = CategoryType.EXPENSE),
        Category(id = "cat-salary", name = "Salary", icon = "banknote.fill", type = CategoryType.INCOME)
    )

    @Test
    fun `expense with amount and food category`() {
        val result = VoiceTransactionParser.parse("Spent 500 on groceries", categories)
        assertEquals(500.0, result.amount)
        assertEquals(CategoryType.EXPENSE, result.type)
        assertEquals("cat-food", result.category?.id)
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
        assertEquals("cat-transport", result.category?.id)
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
}
