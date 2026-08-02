package com.lazycoder.expensemonitor.data.repository

import com.lazycoder.expensemonitor.data.local.entity.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun observeAll(): Flow<List<Category>>
    suspend fun fetchAll(): List<Category>
    suspend fun add(category: Category)
    suspend fun update(category: Category)
    suspend fun delete(category: Category)
}
