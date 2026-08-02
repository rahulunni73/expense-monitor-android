package com.lazycoder.expensemonitor.data.repository

import com.lazycoder.expensemonitor.data.local.dao.CategoryDao
import com.lazycoder.expensemonitor.data.local.defaultCategories
import com.lazycoder.expensemonitor.data.local.entity.Category
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao
) : CategoryRepository {

    private val seedingMutex = Mutex()
    private var isSeeded = false

    // Backfills any default categories missing by ID, rather than only seeding when the
    // table is completely empty — the default set has grown across build phases (e.g.
    // the Phase 4 "Loan & Chit Payments" category), and an install that already had data
    // from an earlier phase would otherwise never receive categories added later.
    private suspend fun ensureSeeded() {
        if (isSeeded) return
        seedingMutex.withLock {
            if (isSeeded) return
            val existingIds = categoryDao.getAll().map { it.id }.toSet()
            val missingDefaults = defaultCategories.filter { it.id !in existingIds }
            if (missingDefaults.isNotEmpty()) {
                categoryDao.insertAll(missingDefaults)
            }
            isSeeded = true
        }
    }

    override fun observeAll(): Flow<List<Category>> = flow {
        ensureSeeded()
        emitAll(categoryDao.observeAll())
    }

    override suspend fun fetchAll(): List<Category> {
        ensureSeeded()
        return categoryDao.getAll()
    }

    override suspend fun add(category: Category) {
        ensureSeeded()
        categoryDao.insert(category)
    }

    override suspend fun update(category: Category) {
        ensureSeeded()
        categoryDao.update(category)
    }

    override suspend fun delete(category: Category) {
        ensureSeeded()
        categoryDao.delete(category)
    }
}
