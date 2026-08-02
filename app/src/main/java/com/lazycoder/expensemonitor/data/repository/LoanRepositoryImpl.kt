package com.lazycoder.expensemonitor.data.repository

import com.lazycoder.expensemonitor.data.local.dao.LoanDao
import com.lazycoder.expensemonitor.data.local.entity.Loan
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LoanRepositoryImpl @Inject constructor(
    private val loanDao: LoanDao
) : LoanRepository {

    override fun observeAll(): Flow<List<Loan>> = loanDao.observeAll()

    override suspend fun fetchAll(): List<Loan> = loanDao.getAll()

    override suspend fun add(loan: Loan) = loanDao.insert(loan)

    override suspend fun update(loan: Loan) = loanDao.update(loan)

    override suspend fun delete(loan: Loan) = loanDao.delete(loan)
}
