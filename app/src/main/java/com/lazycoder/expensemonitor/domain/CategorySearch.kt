package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.CategoryIds
import com.lazycoder.expensemonitor.data.local.entity.Category
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import com.lazycoder.expensemonitor.data.local.entity.Transaction

/** What Search offers: today's categories, then the old ones that still have entries. */
data class FilterOptions(val current: List<Category> = emptyList(), val older: List<Category> = emptyList())

fun searchFilterOptions(categories: List<Category>, transactions: List<Transaction>, type: CategoryType): FilterOptions {
    val borrowAndLend = if (type == CategoryType.EXPENSE) {
        categories.filter { it.id == CategoryIds.BORROW_LEND }
    } else {
        categories.subcategoriesOf(CategoryIds.BORROW_LEND).filter { it.type == type }
    }
    val current = categories.selectableMainCategories(type) + borrowAndLend
    val namesWithOldEntries = transactions.filter { it.categoryId == null && it.type == type }.map { it.category }.toSet()
    val older = categories.filter { old ->
        old.isArchived && old.parentId == null && old.type == type &&
            old.name in namesWithOldEntries && current.none { it.name == old.name }
    }
    return FilterOptions(current, older)
}

/** A main category covers its subcategories. Entries from before two levels have no id and
 * are matched by name. */
fun List<Transaction>.inCategories(selected: List<Category>, all: List<Category>): List<Transaction> {
    val parentOf = all.associate { it.id to it.parentId }
    val selectedIds = selected.map { it.id }.toSet()
    return filter { transaction ->
        val id = transaction.categoryId
        if (id != null) {
            id in selectedIds || parentOf[id] in selectedIds
        } else {
            selected.any { it.type == transaction.type && it.name == transaction.category }
        }
    }
}
