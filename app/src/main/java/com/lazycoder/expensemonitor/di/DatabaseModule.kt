package com.lazycoder.expensemonitor.di

import android.content.Context
import androidx.room.Room
import com.lazycoder.expensemonitor.data.local.AppDatabase
import com.lazycoder.expensemonitor.data.local.MIGRATION_1_2
import com.lazycoder.expensemonitor.data.local.MIGRATION_2_3
import com.lazycoder.expensemonitor.data.local.MIGRATION_3_4
import com.lazycoder.expensemonitor.data.local.MIGRATION_4_5
import com.lazycoder.expensemonitor.data.local.MIGRATION_5_6
import com.lazycoder.expensemonitor.data.local.MIGRATION_6_7
import com.lazycoder.expensemonitor.data.local.dao.CategoryDao
import com.lazycoder.expensemonitor.data.local.dao.ChitFundDao
import com.lazycoder.expensemonitor.data.local.dao.DebtDao
import com.lazycoder.expensemonitor.data.local.dao.LoanDao
import com.lazycoder.expensemonitor.data.local.dao.TransactionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "expense_monitor.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
            .build()

    @Provides
    fun provideTransactionDao(database: AppDatabase): TransactionDao = database.transactionDao()

    @Provides
    fun provideCategoryDao(database: AppDatabase): CategoryDao = database.categoryDao()

    @Provides
    fun provideLoanDao(database: AppDatabase): LoanDao = database.loanDao()

    @Provides
    fun provideChitFundDao(database: AppDatabase): ChitFundDao = database.chitFundDao()

    @Provides
    fun provideDebtDao(database: AppDatabase): DebtDao = database.debtDao()
}