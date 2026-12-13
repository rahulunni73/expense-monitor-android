package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.CategoryIds
import com.lazycoder.expensemonitor.data.local.defaultCategories
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import com.lazycoder.expensemonitor.data.repository.LoanRepository
import com.lazycoder.expensemonitor.data.repository.TransactionRepository
import com.lazycoder.expensemonitor.util.CurrencyFormatter
import java.util.Date
import java.util.UUID
import javax.inject.Inject

/** Closes a loan early and records the lump sum as an expense. There is no way to reopen a
 * foreclosed loan; every unpaid installment simply stops being due. */
class ForecloseLoanUseCase @Inject constructor(
    private val loanRepository: LoanRepository,
    private val transactionRepository: TransactionRepository
) {
    suspend operator fun invoke(loanId: String, date: Date, outstanding: Double, fee: Double) {
        val loan = loanRepository.fetchAll().firstOrNull { it.id == loanId } ?: return
        if (loan.isForeclosed) return
        loanRepository.update(
            loan.copy(
                foreclosedDate = date,
                foreclosureOutstandingAmount = outstanding,
                foreclosureFee = fee
            )
        )
        val category = defaultCategories.first { it.id == CategoryIds.LOAN_EMI }
        transactionRepository.add(
            Transaction(
                id = UUID.randomUUID().toString(),
                title = if (fee > 0) {
                    "${loan.name} — Foreclosure (includes ${CurrencyFormatter.format(fee)} fee)"
                } else {
                    "${loan.name} — Foreclosure"
                },
                amount = outstanding + fee,
                category = category.name,
                type = category.type,
                date = date,
                categoryIcon = category.icon,
                categoryId = category.id,
                // Linked to the loan but to no installment, see isInstallmentPayment.
                linkedLoanId = loan.id
            )
        )
    }
}
