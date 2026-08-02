package com.lazycoder.expensemonitor.data.repository

import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import kotlinx.coroutines.flow.Flow

interface ChitFundRepository {
    fun observeAll(): Flow<List<ChitFund>>
    suspend fun fetchAll(): List<ChitFund>
    suspend fun add(chitFund: ChitFund)
    suspend fun update(chitFund: ChitFund)
    suspend fun delete(chitFund: ChitFund)
}
