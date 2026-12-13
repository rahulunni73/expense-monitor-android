package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.CategoryIds
import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import com.lazycoder.expensemonitor.data.local.entity.LoanType

/** Which locked category an automatic entry goes under. */
fun installmentCategoryId(type: LoanType): String =
    if (type == LoanType.CREDIT_CARD) CategoryIds.CARD_BILL else CategoryIds.LOAN_EMI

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
