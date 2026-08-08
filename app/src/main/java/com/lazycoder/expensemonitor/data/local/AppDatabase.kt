package com.lazycoder.expensemonitor.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.lazycoder.expensemonitor.data.local.dao.CategoryDao
import com.lazycoder.expensemonitor.data.local.dao.ChitFundDao
import com.lazycoder.expensemonitor.data.local.dao.DebtDao
import com.lazycoder.expensemonitor.data.local.dao.LoanDao
import com.lazycoder.expensemonitor.data.local.dao.TransactionDao
import com.lazycoder.expensemonitor.data.local.entity.Category
import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import com.lazycoder.expensemonitor.data.local.entity.Debt
import com.lazycoder.expensemonitor.data.local.entity.Loan
import com.lazycoder.expensemonitor.data.local.entity.Transaction

@Database(
    entities = [
        Transaction::class,
        Category::class,
        Loan::class,
        ChitFund::class,
        Debt::class
    ],
    version = 5,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun loanDao(): LoanDao
    abstract fun chitFundDao(): ChitFundDao
    abstract fun debtDao(): DebtDao
}