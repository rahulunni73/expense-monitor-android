package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.CategoryIds
import com.lazycoder.expensemonitor.data.local.entity.Debt
import com.lazycoder.expensemonitor.data.local.entity.DebtDirection
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import com.lazycoder.expensemonitor.data.repository.DebtRepository
import com.lazycoder.expensemonitor.data.repository.TransactionRepository
import java.util.Date
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DebtLedgerTest {

    private class FakeDebts : DebtRepository {
        val rows = linkedMapOf<String, Debt>()
        override fun observeAll(): Flow<List<Debt>> = emptyFlow()
        override suspend fun fetchAll() = rows.values.toList()
        override suspend fun add(debt: Debt) { rows[debt.id] = debt }
        override suspend fun update(debt: Debt) { rows[debt.id] = debt }
        override suspend fun delete(debt: Debt) { rows.remove(debt.id) }
    }

    private class FakeTransactions : TransactionRepository {
        val rows = linkedMapOf<String, Transaction>()
        override fun observeAll(): Flow<List<Transaction>> = emptyFlow()
        override suspend fun fetchAll() = rows.values.toList()
        override suspend fun add(transaction: Transaction) { rows[transaction.id] = transaction }
        override suspend fun update(transaction: Transaction) { rows[transaction.id] = transaction }
        override suspend fun delete(transaction: Transaction) { rows.remove(transaction.id) }
    }

    private val debts = FakeDebts()
    private val transactions = FakeTransactions()
    private val ledger = DebtLedger(debts, transactions)

    private val borrowed = Debt(
        id = "d1", personName = "Anil", direction = DebtDirection.OWED_BY_ME, amount = 10_000.0, date = Date(0)
    )

    private fun entries() = transactions.rows.values.toList()
    private fun debt() = debts.rows.getValue("d1")

    @Test
    fun addingADebtRecordsTheMoney() = runBlocking {
        ledger.create(borrowed)
        val entry = entries().single()
        assertEquals("Borrowed from Anil", entry.title)
        assertEquals(CategoryIds.BORROWED, entry.categoryId)
        assertEquals("d1", entry.linkedDebtId)
        assertEquals(10_000.0, entries().periodSummary().left, 0.0)
        assertEquals(0.0, entries().periodSummary().earned, 0.0)
    }

    @Test
    fun interestIsSpendingAndDoesNotReduceTheDebt() = runBlocking {
        ledger.create(borrowed)
        ledger.logRepayment("d1", amount = 4_000.0, interest = 200.0, date = Date(1))
        assertEquals(4_000.0, debt().amountRepaid, 0.0)
        assertEquals(200.0, entries().periodSummary().spent, 0.0)
        assertEquals(5_800.0, entries().periodSummary().left, 0.0)
    }

    @Test
    fun deletingARepaymentReopensTheDebt() = runBlocking {
        ledger.create(borrowed)
        ledger.logRepayment("d1", amount = 10_000.0, interest = 0.0, date = Date(1))
        assertTrue(debt().isSettled)

        ledger.deleteEntry(entries().single { it.categoryId == CategoryIds.PAID_BACK })
        assertFalse(debt().isSettled)
        assertNull(debt().settledDate)
        assertEquals(0.0, debt().amountRepaid, 0.0)
    }

    @Test
    fun theOpeningEntryCannotBeDeletedByItself() = runBlocking {
        ledger.create(borrowed)
        ledger.deleteEntry(entries().single())
        assertEquals(1, entries().size)
    }

    @Test
    fun editingUpdatesTheEntries() = runBlocking {
        ledger.create(borrowed)
        ledger.logRepayment("d1", amount = 4_000.0, interest = 0.0, date = Date(1))
        ledger.edit(debt().copy(personName = "Anil Kumar", amount = 4_000.0))

        assertEquals(listOf("Borrowed from Anil Kumar", "Paid back to Anil Kumar"), entries().map { it.title })
        assertEquals(4_000.0, entries().first().amount, 0.0)
        assertTrue(debt().isSettled)
    }

    @Test
    fun anOlderDebtGetsNoOpeningEntry() = runBlocking {
        debts.add(borrowed)
        ledger.edit(borrowed.copy(amount = 12_000.0))
        assertTrue(entries().isEmpty())
    }

    @Test
    fun deletingADebtDeletesItsEntries() = runBlocking {
        ledger.create(borrowed)
        ledger.logRepayment("d1", amount = 1_000.0, interest = 50.0, date = Date(1))
        ledger.delete(debt())
        assertTrue(entries().isEmpty())
        assertTrue(debts.rows.isEmpty())
    }
}
