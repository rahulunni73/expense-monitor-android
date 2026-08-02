package com.lazycoder.expensemonitor.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "loans")
data class Loan(
    @PrimaryKey val id: String,
    val name: String,
    val type: LoanType,                   // LOAN | CREDIT_CARD
    val installmentAmount: Double,
    val startDate: Date,
    val numberOfInstallments: Int,
    val lender: String? = null,
    val principalAmount: Double = 0.0,
    val paidInstallments: List<Int> = emptyList(),  // 1-based installment numbers
    val penalties: List<InstallmentPenalty> = emptyList(),
    val note: String? = null
)

enum class LoanType { LOAN, CREDIT_CARD }