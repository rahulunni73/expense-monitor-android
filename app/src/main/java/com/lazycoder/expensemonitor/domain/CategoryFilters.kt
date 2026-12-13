package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.CategoryIds
import com.lazycoder.expensemonitor.data.local.entity.Category
import com.lazycoder.expensemonitor.data.local.entity.CategoryType

/** Main categories a user can pick by hand. Borrowing & lending is filled in by the Debts
 * section, so it is never offered. */
fun List<Category>.selectableMainCategories(type: CategoryType): List<Category> =
    filter { it.type == type && !it.isArchived && it.parentId == null && it.id != CategoryIds.BORROW_LEND }
