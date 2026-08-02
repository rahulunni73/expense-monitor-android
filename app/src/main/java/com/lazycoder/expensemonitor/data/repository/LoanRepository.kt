package com.lazycoder.expensemonitor.data.repository

import com.lazycoder.expensemonitor.data.local.entity.Loan
import kotlinx.coroutines.flow.Flow

interface LoanRepository {
    fun observeAll(): Flow<List<Loan>>
    suspend fun fetchAll(): List<Loan>
    suspend fun add(loan: Loan)
    suspend fun update(loan: Loan)
    suspend fun delete(loan: Loan)
}
