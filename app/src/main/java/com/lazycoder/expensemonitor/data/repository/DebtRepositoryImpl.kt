package com.lazycoder.expensemonitor.data.repository

import com.lazycoder.expensemonitor.data.local.dao.DebtDao
import com.lazycoder.expensemonitor.data.local.entity.Debt
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class DebtRepositoryImpl @Inject constructor(
    private val debtDao: DebtDao
) : DebtRepository {

    override fun observeAll(): Flow<List<Debt>> = debtDao.observeAll()

    override suspend fun fetchAll(): List<Debt> = debtDao.getAll()

    override suspend fun add(debt: Debt) = debtDao.insert(debt)

    override suspend fun update(debt: Debt) = debtDao.update(debt)

    override suspend fun delete(debt: Debt) = debtDao.delete(debt)
}
