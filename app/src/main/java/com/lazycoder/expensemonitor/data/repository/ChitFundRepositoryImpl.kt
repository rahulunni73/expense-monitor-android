package com.lazycoder.expensemonitor.data.repository

import com.lazycoder.expensemonitor.data.local.dao.ChitFundDao
import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ChitFundRepositoryImpl @Inject constructor(
    private val chitFundDao: ChitFundDao
) : ChitFundRepository {

    override fun observeAll(): Flow<List<ChitFund>> = chitFundDao.observeAll()

    override suspend fun fetchAll(): List<ChitFund> = chitFundDao.getAll()

    override suspend fun add(chitFund: ChitFund) = chitFundDao.insert(chitFund)

    override suspend fun update(chitFund: ChitFund) = chitFundDao.update(chitFund)

    override suspend fun delete(chitFund: ChitFund) = chitFundDao.delete(chitFund)
}
