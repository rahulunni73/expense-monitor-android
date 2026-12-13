package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import com.lazycoder.expensemonitor.data.local.entity.InstallmentPenalty
import com.lazycoder.expensemonitor.data.local.entity.Loan
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import com.lazycoder.expensemonitor.data.repository.CategoryRepository
import com.lazycoder.expensemonitor.data.repository.ChitFundRepository
import com.lazycoder.expensemonitor.data.repository.LoanRepository
import com.lazycoder.expensemonitor.data.repository.TransactionRepository
import com.lazycoder.expensemonitor.util.CurrencyFormatter
import java.util.Date
import java.util.UUID
import javax.inject.Inject

/** Shared "mark an installment paid" logic for both Loans and Chit Funds — updates the
 * paid list (+ penalty if any), then creates the linked expense Transaction, per spec
 * §5.6. Penalties are never computed here, only ever what the caller passes in from the
 * overdue confirmation dialog. */
class MarkInstallmentPaidUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository
) {
    suspend fun markLoanInstallmentPaid(
        loan: Loan,
        installmentNumber: Int,
        paidDate: Date,
        penalty: Double,
        loanRepository: LoanRepository
    ) {
        val categoryId = installmentCategoryId(loan.type)
        val category = categoryRepository.fetchAll().first { it.id == categoryId }
        loanRepository.update(
            loan.copy(
                paidInstallments = loan.paidInstallments + installmentNumber,
                penalties = appendPenaltyIfAny(loan.penalties, installmentNumber, penalty)
            )
        )
        transactionRepository.add(
            linkedTransaction(
                name = loan.name,
                kind = "Installment",
                installmentNumber = installmentNumber,
                baseAmount = loan.installmentAmount,
                penalty = penalty,
                paidDate = paidDate,
                categoryId = category.id,
                categoryName = category.name,
                categoryIcon = category.icon,
                linkedLoanId = loan.id,
                linkedChitFundId = null
            )
        )
    }

    suspend fun markChitContributionPaid(
        chitFund: ChitFund,
        installmentNumber: Int,
        paidDate: Date,
        penalty: Double,
        chitFundRepository: ChitFundRepository
    ) {
        val categoryId = chitContributionCategoryId(chitFund, installmentNumber)
        val category = categoryRepository.fetchAll().first { it.id == categoryId }
        chitFundRepository.update(
            chitFund.copy(
                paidContributions = chitFund.paidContributions + installmentNumber,
                penalties = appendPenaltyIfAny(chitFund.penalties, installmentNumber, penalty)
            )
        )
        transactionRepository.add(
            linkedTransaction(
                name = chitFund.name,
                kind = "Contribution",
                installmentNumber = installmentNumber,
                baseAmount = chitFund.monthlyContribution,
                penalty = penalty,
                paidDate = paidDate,
                categoryId = category.id,
                categoryName = category.name,
                categoryIcon = category.icon,
                linkedLoanId = null,
                linkedChitFundId = chitFund.id
            )
        )
    }

    /** Un-marks the highest-numbered paid installment, drops any penalty recorded for
     * it, and deletes the linked Transaction that was created when it was paid — keeps
     * the ledger consistent rather than leaving an orphaned expense behind. No-op if
     * nothing has been paid yet. */
    suspend fun undoLastLoanPayment(loan: Loan, loanRepository: LoanRepository) {
        val lastPaid = loan.paidInstallments.maxOrNull() ?: return
        loanRepository.update(
            loan.copy(
                paidInstallments = loan.paidInstallments - lastPaid,
                penalties = loan.penalties.filterNot { it.installmentNumber == lastPaid }
            )
        )
        deleteLinkedTransaction(linkedLoanId = loan.id, linkedChitFundId = null, installmentNumber = lastPaid)
    }

    suspend fun undoLastChitContribution(chitFund: ChitFund, chitFundRepository: ChitFundRepository) {
        val lastPaid = chitFund.paidContributions.maxOrNull() ?: return
        chitFundRepository.update(
            chitFund.copy(
                paidContributions = chitFund.paidContributions - lastPaid,
                penalties = chitFund.penalties.filterNot { it.installmentNumber == lastPaid }
            )
        )
        deleteLinkedTransaction(linkedLoanId = null, linkedChitFundId = chitFund.id, installmentNumber = lastPaid)
    }

    private suspend fun deleteLinkedTransaction(linkedLoanId: String?, linkedChitFundId: String?, installmentNumber: Int) {
        val linkedTransaction = transactionRepository.fetchAll().firstOrNull {
            it.linkedLoanId == linkedLoanId &&
                it.linkedChitFundId == linkedChitFundId &&
                it.linkedInstallmentNumber == installmentNumber
        }
        linkedTransaction?.let { transactionRepository.delete(it) }
    }

    private fun appendPenaltyIfAny(
        penalties: List<InstallmentPenalty>,
        installmentNumber: Int,
        penalty: Double
    ): List<InstallmentPenalty> =
        if (penalty > 0) penalties + InstallmentPenalty(installmentNumber, penalty) else penalties

    private fun linkedTransaction(
        name: String,
        kind: String,
        installmentNumber: Int,
        baseAmount: Double,
        penalty: Double,
        paidDate: Date,
        categoryId: String,
        categoryName: String,
        categoryIcon: String,
        linkedLoanId: String?,
        linkedChitFundId: String?
    ) = Transaction(
        id = UUID.randomUUID().toString(),
        title = if (penalty > 0) {
            "$name — $kind #$installmentNumber (includes ${CurrencyFormatter.format(penalty)} late penalty)"
        } else {
            "$name — $kind #$installmentNumber"
        },
        amount = baseAmount + penalty,
        category = categoryName,
        type = CategoryType.EXPENSE,
        date = paidDate,
        categoryIcon = categoryIcon,
        categoryId = categoryId,
        note = null,
        linkedLoanId = linkedLoanId,
        linkedChitFundId = linkedChitFundId,
        linkedInstallmentNumber = installmentNumber
    )
}
