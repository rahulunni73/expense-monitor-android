package com.lazycoder.expensemonitor.domain

import java.util.Calendar
import java.util.Date

enum class InstallmentStatus { PAID, OVERDUE, PENDING }

/** Shared installment-schedule math for Loans and Chit Funds — identical arithmetic for
 * both per spec, kept as one stateless object taking primitives rather than a common
 * interface on the entities, since Loan/ChitFund don't share field names. */
object InstallmentScheduler {

    /** Installment n's due date = startDate + (n - 1) months. Relies on
     * java.util.Calendar's own day-of-month clamping for shorter months (e.g. starting
     * on the 31st rolls to the last valid day) rather than hand-rolled clamping logic. */
    fun dueDate(startDate: Date, installmentNumber: Int): Date {
        val calendar = Calendar.getInstance().apply {
            time = startDate
            add(Calendar.MONTH, installmentNumber - 1)
        }
        return calendar.time
    }

    /** Paid status always wins over the date comparison. */
    fun status(installmentNumber: Int, paidList: List<Int>, dueDate: Date): InstallmentStatus {
        if (installmentNumber in paidList) return InstallmentStatus.PAID
        val startOfToday = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time
        return if (dueDate.before(startOfToday)) InstallmentStatus.OVERDUE else InstallmentStatus.PENDING
    }

    /** First non-paid installment number in schedule order, or null if every
     * installment through `count` has been paid. */
    fun nextDue(count: Int, paidList: List<Int>): Int? =
        (1..count).firstOrNull { it !in paidList }
}
