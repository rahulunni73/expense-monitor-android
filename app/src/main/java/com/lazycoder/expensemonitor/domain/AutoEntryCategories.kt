package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.CategoryIds
import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import com.lazycoder.expensemonitor.data.local.entity.LoanType
import com.lazycoder.expensemonitor.data.local.entity.Transaction

/** Which locked category an automatic entry goes under. */
fun installmentCategoryId(type: LoanType): String =
    if (type == LoanType.CREDIT_CARD) CategoryIds.CARD_BILL else CategoryIds.LOAN_EMI

/** A scheduled installment or contribution, as opposed to a foreclosure. Only these count
 * towards what was paid against this month's dues. */
val Transaction.isInstallmentPayment: Boolean get() = linkedInstallmentNumber != null

/** Contributions up to and including the payout month are savings; once the chit money has
 * been collected, the later ones repay it. */
fun chitContributionCategoryId(chitFund: ChitFund, installmentNumber: Int): String {
    val payoutMonth = chitFund.payoutMonth
    return if (payoutMonth != null && installmentNumber > payoutMonth) {
        CategoryIds.CHIT_REPAYMENT
    } else {
        CategoryIds.CHIT_SAVINGS
    }
}
