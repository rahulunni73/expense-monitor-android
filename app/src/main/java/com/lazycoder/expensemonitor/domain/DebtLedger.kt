package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.entity.Debt
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import com.lazycoder.expensemonitor.data.repository.DebtRepository
import com.lazycoder.expensemonitor.data.repository.TransactionRepository
import java.util.Date
import javax.inject.Inject

/** Every change to a debt goes through here, so the debt and its entries in Transactions
 * cannot drift apart. */
class DebtLedger @Inject constructor(
    private val debtRepository: DebtRepository,
    private val transactionRepository: TransactionRepository
) {

    suspend fun create(debt: Debt) {
        debtRepository.add(debt)
        transactionRepository.add(debtEntry(debt, DebtEntryKind.OPENING, debt.amount, debt.date))
    }

    /** Debts added before entries were recorded have no opening entry and get none here. */
    suspend fun edit(debt: Debt) {
        debtRepository.update(debt.withRepaid(debt.amountRepaid, Date()))
        entriesOf(debt.id)
            .filter { it.categoryId != null }
            .forEach { entry ->
                val kind = entry.debtEntryKind
                val isOpening = kind == DebtEntryKind.OPENING
                val rebuilt = debtEntry(
                    debt = debt,
                    kind = kind,
                    amount = if (isOpening) debt.amount else entry.amount,
                    date = if (isOpening) debt.date else entry.date,
                    id = entry.id
                )
                transactionRepository.update(rebuilt.copy(note = entry.note))
            }
    }

    /** [interest] is money on top and does not reduce what is owed. */
    suspend fun logRepayment(debtId: String, amount: Double, interest: Double, date: Date) {
        val debt = debtRepository.fetchAll().firstOrNull { it.id == debtId } ?: return
        val repaid = amount.coerceIn(0.0, maxOf(debt.amount - debt.amountRepaid, 0.0))
        if (repaid > 0) {
            debtRepository.update(debt.withRepaid(debt.amountRepaid + repaid, date))
            transactionRepository.add(debtEntry(debt, DebtEntryKind.REPAYMENT, repaid, date))
        }
        if (interest > 0) {
            transactionRepository.add(debtEntry(debt, DebtEntryKind.INTEREST, interest, date))
        }
    }

    /** The opening entry stands for the debt itself, so it goes only when the debt does. */
    suspend fun deleteEntry(entry: Transaction) {
        val debt = debtRepository.fetchAll().firstOrNull { it.id == entry.linkedDebtId } ?: return
        if (entry.debtEntryKind == DebtEntryKind.OPENING) return
        transactionRepository.delete(entry)
        if (entry.debtEntryKind == DebtEntryKind.REPAYMENT) {
            val repaid = maxOf(debt.amountRepaid - entry.amount, 0.0)
            debtRepository.update(debt.withRepaid(repaid, Date()))
        }
    }

    suspend fun delete(debt: Debt) {
        entriesOf(debt.id).forEach { transactionRepository.delete(it) }
        debtRepository.delete(debt)
    }

    private suspend fun entriesOf(debtId: String) =
        transactionRepository.fetchAll().filter { it.linkedDebtId == debtId }
}
