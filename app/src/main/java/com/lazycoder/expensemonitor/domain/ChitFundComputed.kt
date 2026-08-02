package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.entity.ChitFund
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
    get() = InstallmentScheduler.dueDate(startDate, numberOfMonths)

val ChitFund.totalPenalties: Double
    get() = penalties.sumOf { it.amount }

fun ChitFund.statusForInstallment(installmentNumber: Int): InstallmentStatus =
    InstallmentScheduler.status(
        installmentNumber,
        paidContributions,
        InstallmentScheduler.dueDate(startDate, installmentNumber)
    )
