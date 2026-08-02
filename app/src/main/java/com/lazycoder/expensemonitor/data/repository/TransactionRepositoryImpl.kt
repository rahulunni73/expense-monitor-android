package com.lazycoder.expensemonitor.data.repository

import com.lazycoder.expensemonitor.data.local.dao.TransactionDao
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao
) : TransactionRepository {

    override fun observeAll(): Flow<List<Transaction>> = transactionDao.observeAll()

    override suspend fun fetchAll(): List<Transaction> = transactionDao.getAll()

    override suspend fun add(transaction: Transaction) = transactionDao.insert(transaction)

    override suspend fun update(transaction: Transaction) = transactionDao.update(transaction)

    override suspend fun delete(transaction: Transaction) = transactionDao.delete(transaction)
}
