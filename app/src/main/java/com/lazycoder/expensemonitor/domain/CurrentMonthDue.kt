package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import com.lazycoder.expensemonitor.data.local.entity.Loan
import java.util.Date

/** Whether the loan/chit fund's *next unpaid* installment is due inside the real current
 * calendar month — shared by Reports' Burden Ratio card and Home's EMI/Chit summary card,
 * both of which need "due this month" independent of any period the user might be
 * browsing elsewhere.
 *
 * Must go through nextDueInstallment/nextDueContribution (which already correctly skips
 * paid installments) rather than re-scanning 1..count by date alone — a plain date scan
 * would find an installment whose *scheduled* date falls this month even if it was
 * already paid, incorrectly counting it as still due. Since payment is strictly
 * sequential, the next unpaid installment is the only one that can ever be "due" for the
 * current month; if it's already paid, nothing is due this month at all. */
val Loan.dueThisMonth: Double
    get() {
        val next = nextDueInstallment ?: return 0.0
        val currentMonth = ReportPeriod.rangeFor(ReportGranularity.MONTH, Date())
        val dueDate = InstallmentScheduler.dueDate(startDate, next)
        return if (dueDate >= currentMonth.start && dueDate < currentMonth.endExclusive) installmentAmount else 0.0
    }

val ChitFund.dueThisMonth: Double
    get() {
        val next = nextDueContribution ?: return 0.0
        val currentMonth = ReportPeriod.rangeFor(ReportGranularity.MONTH, Date())
        val dueDate = InstallmentScheduler.dueDate(startDate, next)
        return if (dueDate >= currentMonth.start && dueDate < currentMonth.endExclusive) monthlyContribution else 0.0
    }
