package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import com.lazycoder.expensemonitor.data.local.entity.Loan
import java.util.Date

/** Whichever installment (if any) is due inside the real current calendar month — shared
 * by Reports' Burden Ratio card and Home's EMI/Chit summary card, both of which need
 * "due this month" independent of any period the user might be browsing elsewhere. */
val Loan.dueThisMonth: Double
    get() {
        val currentMonth = ReportPeriod.rangeFor(ReportGranularity.MONTH, Date())
        return (1..numberOfInstallments)
            .firstOrNull { number ->
                InstallmentScheduler.dueDate(startDate, number).let { it >= currentMonth.start && it < currentMonth.endExclusive }
            }
            ?.let { installmentAmount } ?: 0.0
    }

val ChitFund.dueThisMonth: Double
    get() {
        val currentMonth = ReportPeriod.rangeFor(ReportGranularity.MONTH, Date())
        return (1..numberOfMonths)
            .firstOrNull { number ->
                InstallmentScheduler.dueDate(startDate, number).let { it >= currentMonth.start && it < currentMonth.endExclusive }
            }
            ?.let { monthlyContribution } ?: 0.0
    }
