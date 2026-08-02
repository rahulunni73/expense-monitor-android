package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.entity.Loan
import java.util.Date

val Loan.nextDueInstallment: Int?
    get() = InstallmentScheduler.nextDue(numberOfInstallments, paidInstallments)

val Loan.isCompleted: Boolean
    get() = nextDueInstallment == null

val Loan.totalPayable: Double
    get() = installmentAmount * numberOfInstallments

val Loan.totalInterest: Double
    get() = maxOf(totalPayable - principalAmount, 0.0)

val Loan.remainingBalance: Double
    get() = (numberOfInstallments - paidInstallments.size) * installmentAmount

val Loan.endDate: Date
    get() = InstallmentScheduler.dueDate(startDate, numberOfInstallments)

val Loan.totalPenalties: Double
    get() = penalties.sumOf { it.amount }

fun Loan.statusForInstallment(installmentNumber: Int): InstallmentStatus =
    InstallmentScheduler.status(
        installmentNumber,
        paidInstallments,
        InstallmentScheduler.dueDate(startDate, installmentNumber)
    )
