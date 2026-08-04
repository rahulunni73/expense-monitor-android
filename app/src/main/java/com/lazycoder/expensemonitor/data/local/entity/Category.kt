package com.lazycoder.expensemonitor.data.local.entity


import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey val id: String,
    val name: String,
    val icon: String,// icon identifier (see §11 icon mapping)
    val type: CategoryType,
    val isSystemDefined: Boolean = false, // seeded defaults are protected from edit/delete
    val budgetAmount: Double? = null,     // null = no budget set for this category
    val description: String? = null       // user-entered note on what this category is for
)