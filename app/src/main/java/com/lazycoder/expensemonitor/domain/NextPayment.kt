package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import com.lazycoder.expensemonitor.data.local.entity.Loan
import java.util.Calendar
import java.util.Date
import kotlin.math.roundToInt

/** The soonest unpaid installment of any loan, credit card or chit fund. Exactly one of
 * the two ids is set. */
data class NextPayment(
    val name: String,
    val amount: Double,
    val dueDate: Date,
    val loanId: String? = null,
    val chitFundId: String? = null
) {
    /** Negative when overdue. */
    fun daysAway(today: Date): Int =
        // Rounded, because a day is not always 24 hours long where clocks change.
        ((startOfDay(dueDate).time - startOfDay(today).time) / 86_400_000.0).roundToInt()
}

fun nextPayment(loans: List<Loan>, chitFunds: List<ChitFund>): NextPayment? {
    val loanPayments = loans.mapNotNull { loan ->
        loan.nextDueInstallment?.let {
            NextPayment(loan.name, loan.installmentAmount, InstallmentScheduler.dueDate(loan.startDate, it), loanId = loan.id)
        }
    }
    val chitPayments = chitFunds.mapNotNull { chitFund ->
        chitFund.nextDueContribution?.let {
            NextPayment(chitFund.name, chitFund.monthlyContribution, chitFund.dueDateFor(it), chitFundId = chitFund.id)
        }
    }
    return (loanPayments + chitPayments).minByOrNull { it.dueDate }
}

private fun startOfDay(date: Date): Date = Calendar.getInstance().apply {
    time = date
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.time
