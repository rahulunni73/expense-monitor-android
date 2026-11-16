package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.entity.Loan
import java.util.Date

val Loan.isForeclosed: Boolean
    get() = foreclosedDate != null

val Loan.foreclosureTotalPaid: Double
    get() = (foreclosureOutstandingAmount ?: 0.0) + (foreclosureFee ?: 0.0)

/** How many scheduled installments the foreclosure cancelled. */
val Loan.cancelledInstallmentCount: Int
    get() = if (isForeclosed) numberOfInstallments - paidInstallments.size else 0

/** A foreclosed loan has nothing left to pay, so no reminders, due totals or "next due"
 * status ever apply to it again — every consumer (Home, Reports, reminders, the active
 * list) already goes through this property, so returning null here is the whole switch. */
val Loan.nextDueInstallment: Int?
    get() = if (isForeclosed) null else InstallmentScheduler.nextDue(numberOfInstallments, paidInstallments)

val Loan.isCompleted: Boolean
    get() = nextDueInstallment == null

val Loan.totalPayable: Double
    get() = installmentAmount * numberOfInstallments

val Loan.totalInterest: Double
    get() = maxOf(totalPayable - principalAmount, 0.0)

val Loan.remainingBalance: Double
    get() = if (isForeclosed) 0.0 else (numberOfInstallments - paidInstallments.size) * installmentAmount

/** The real last day of the loan: the foreclosure date if it closed early, otherwise the
 * last scheduled installment's due date. */
val Loan.endDate: Date
    get() = foreclosedDate ?: InstallmentScheduler.dueDate(startDate, numberOfInstallments)

val Loan.totalPenalties: Double
    get() = penalties.sumOf { it.amount }

fun Loan.statusForInstallment(installmentNumber: Int): InstallmentStatus =
    InstallmentScheduler.status(
        installmentNumber,
        paidInstallments,
        InstallmentScheduler.dueDate(startDate, installmentNumber)
    )
