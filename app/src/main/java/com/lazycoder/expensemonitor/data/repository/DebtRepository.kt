package com.lazycoder.expensemonitor.data.repository

import com.lazycoder.expensemonitor.data.local.entity.Debt
import kotlinx.coroutines.flow.Flow

interface DebtRepository {
    fun observeAll(): Flow<List<Debt>>
    suspend fun fetchAll(): List<Debt>
    suspend fun add(debt: Debt)
    suspend fun update(debt: Debt)
    suspend fun delete(debt: Debt)
}
