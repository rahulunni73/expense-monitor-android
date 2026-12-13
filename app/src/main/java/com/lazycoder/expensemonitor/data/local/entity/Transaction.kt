package com.lazycoder.expensemonitor.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date


@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey val id: String,
    val title: String,// user-facing "note" field,
    val amount: Double,
    val category: String,// denormalized category NAME,
    val type: CategoryType, // INCOME | EXPENSE
    val date: Date,
    val categoryIcon: String, // denormalized icon, copied
    val note: String? = null, // separate from `title`
    val linkedLoanId: String? = null,
    val linkedChitFundId: String? = null,
    val linkedInstallmentNumber: Int? = null,
    val linkedDebtId: String? = null,
    // The chosen category or subcategory. Null = entry made before two-level categories,
    // which keeps being read by its `category` name alone.
    val categoryId: String? = null,
    val lastModified: Date = Date()
)



enum class CategoryType { INCOME, EXPENSE }