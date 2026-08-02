package com.lazycoder.expensemonitor.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "debts")
data class Debt(
    @PrimaryKey val id: String,
    val personName: String,
    val direction: DebtDirection,         // OWED_TO_ME | OWED_BY_ME
    val amount: Double,
    val date: Date,
    val amountRepaid: Double = 0.0,
    val note: String? = null,
    val isSettled: Boolean = false,
    val settledDate: Date? = null
)

enum class DebtDirection(val title: String) {
    OWED_TO_ME("Owed to Me"),
    OWED_BY_ME("Owed by Me")
}

// computed, not stored:
val Debt.remainingAmount get() = maxOf(amount - amountRepaid, 0.0)
val Debt.progress get() = if (amount > 0) minOf(amountRepaid / amount, 1.0) else 0.0