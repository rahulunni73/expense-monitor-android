package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import java.util.Calendar
import java.util.Date

val ChitFund.nextDueContribution: Int?
    get() = InstallmentScheduler.nextDue(numberOfMonths, paidContributions)

val ChitFund.isCompleted: Boolean
    get() = nextDueContribution == null

val ChitFund.hasReceivedPayout: Boolean
    get() = payoutMonth != null

val ChitFund.totalPayable: Double
    get() = monthlyContribution * numberOfMonths

val ChitFund.remainingBalance: Double
    get() = (numberOfMonths - paidContributions.size) * monthlyContribution

val ChitFund.endDate: Date
    get() = dueDateFor(numberOfMonths)

val ChitFund.totalPenalties: Double
    get() = penalties.sumOf { it.amount }

/** Installment N's due date — FIXED_DATE mode delegates to the same "startDate + N
 * months" math Loans use; WEEKDAY_PATTERN finds the configured weekday/week-of-month
 * fresh within installment N's target month, so drift is impossible (each installment is
 * computed independently, never derived from the previous one). Falls back to FIXED_DATE
 * behavior if the pattern fields are somehow missing, so a malformed row never crashes. */
fun ChitFund.dueDateFor(installmentNumber: Int): Date {
    val weekday = dueDateWeekday
    val weekOfMonth = dueDateWeekOfMonth
    return if (dueDateMode == ChitDueDateMode.WEEKDAY_PATTERN && weekday != null && weekOfMonth != null) {
        val targetMonth = Calendar.getInstance().apply {
            time = startDate
            add(Calendar.MONTH, installmentNumber - 1)
        }
        ChitWeekdayDueDateCalculator.dueDate(targetMonth.get(Calendar.YEAR), targetMonth.get(Calendar.MONTH), weekday, weekOfMonth)
    } else {
        InstallmentScheduler.dueDate(startDate, installmentNumber)
    }
}

fun ChitFund.statusForInstallment(installmentNumber: Int): InstallmentStatus =
    InstallmentScheduler.status(installmentNumber, paidContributions, dueDateFor(installmentNumber))
