package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.CategoryIds
import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import com.lazycoder.expensemonitor.data.local.entity.Loan
import com.lazycoder.expensemonitor.data.local.entity.LoanType
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import com.lazycoder.expensemonitor.data.repository.LoanRepository
import com.lazycoder.expensemonitor.data.repository.TransactionRepository
import java.util.Date
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class LoanEntriesTest {

    private class FakeLoans : LoanRepository {
        val rows = linkedMapOf<String, Loan>()
        override fun observeAll(): Flow<List<Loan>> = emptyFlow()
        override suspend fun fetchAll() = rows.values.toList()
        override suspend fun add(loan: Loan) { rows[loan.id] = loan }
        override suspend fun update(loan: Loan) { rows[loan.id] = loan }
        override suspend fun delete(loan: Loan) { rows.remove(loan.id) }
    }

    private class FakeTransactions : TransactionRepository {
        val rows = mutableListOf<Transaction>()
        override fun observeAll(): Flow<List<Transaction>> = emptyFlow()
        override suspend fun fetchAll() = rows.toList()
        override suspend fun add(transaction: Transaction) { rows.add(transaction) }
        override suspend fun update(transaction: Transaction) = Unit
        override suspend fun delete(transaction: Transaction) { rows.remove(transaction) }
    }

    private val loans = FakeLoans()
    private val transactions = FakeTransactions()
    private val foreclose = ForecloseLoanUseCase(loans, transactions)

    private val loan = Loan(
        id = "l1", name = "Bike loan", type = LoanType.LOAN, installmentAmount = 2_000.0,
        startDate = Date(0), numberOfInstallments = 12
    )

    @Test
    fun foreclosureRecordsOneExpenseOfOutstandingPlusFee() = runBlocking {
        loans.add(loan)
        foreclose("l1", Date(1), outstanding = 15_000.0, fee = 500.0)
        foreclose("l1", Date(1), outstanding = 15_000.0, fee = 500.0)

        val entry = transactions.rows.single()
        assertEquals(15_500.0, entry.amount, 0.0)
        assertEquals(CategoryIds.LOAN_EMI, entry.categoryId)
        assertEquals("l1", entry.linkedLoanId)
        assertFalse(entry.isInstallmentPayment)
        assertEquals(15_500.0, transactions.rows.periodSummary().spent, 0.0)
    }

    @Test
    fun aCardBillAndALoanGoUnderDifferentCategories() {
        assertEquals(CategoryIds.LOAN_EMI, installmentCategoryId(LoanType.LOAN))
        assertEquals(CategoryIds.CARD_BILL, installmentCategoryId(LoanType.CREDIT_CARD))
    }

    @Test
    fun chitPaymentsAreSavingsUpToThePayoutMonthAndRepaymentAfter() {
        val chit = ChitFund(
            id = "c1", name = "Chit", monthlyContribution = 1_000.0, chitValue = 20_000.0, startDate = Date(0),
            numberOfMonths = 20, payoutMonth = 5
        )
        assertEquals(CategoryIds.CHIT_SAVINGS, chitContributionCategoryId(chit, 5))
        assertEquals(CategoryIds.CHIT_REPAYMENT, chitContributionCategoryId(chit, 6))
        assertEquals(CategoryIds.CHIT_SAVINGS, chitContributionCategoryId(chit.copy(payoutMonth = null), 6))
    }
}
