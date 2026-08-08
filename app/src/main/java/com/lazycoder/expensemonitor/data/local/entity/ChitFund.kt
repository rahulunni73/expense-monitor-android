package com.lazycoder.expensemonitor.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.lazycoder.expensemonitor.domain.ChitDueDateMode
import com.lazycoder.expensemonitor.domain.ChitWeekOfMonth
import java.util.Date

@Entity(tableName = "chit_funds")
data class ChitFund(
    @PrimaryKey val id: String,
    val name: String,
    val monthlyContribution: Double,
    val chitValue: Double,
    val startDate: Date,
    val numberOfMonths: Int,
    val organizer: String? = null,
    val paidContributions: List<Int> = emptyList(),
    val payoutMonth: Int? = null,
    val payoutAmount: Double? = null,
    val penalties: List<InstallmentPenalty> = emptyList(),
    val note: String? = null,
    val commissionAmount: Double? = null,    // flat foreman/agent commission, fixed at chit creation
    val discountBidAmount: Double? = null,   // the winning auction bid/discount for the recorded payout month
    val dueDateMode: ChitDueDateMode = ChitDueDateMode.FIXED_DATE,
    val dueDateWeekday: Int? = null,               // Calendar.SUNDAY..Calendar.SATURDAY, only set when WEEKDAY_PATTERN
    val dueDateWeekOfMonth: ChitWeekOfMonth? = null // only set when WEEKDAY_PATTERN
)