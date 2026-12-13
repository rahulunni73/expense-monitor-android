package com.lazycoder.expensemonitor.data.backup

import com.lazycoder.expensemonitor.data.local.defaultCategories
import com.lazycoder.expensemonitor.data.local.entity.Category
import com.lazycoder.expensemonitor.data.local.entity.CategoryType

/** What the categories table should hold after restoring [restored]. A backup made before
 * two-level categories has no subcategory in it, so its categories are archived the same
 * way MIGRATION_6_7 does. Missing defaults are added here because the repository seeds
 * only once per app run. */
fun categoriesAfterRestore(restored: List<Category>): List<Category> {
    val isOldBackup = restored.none { it.parentId != null }
    val kept = if (isOldBackup) {
        restored.map {
            if (it.type == CategoryType.EXPENSE || it.id == "cat-debt-collection") it.copy(isArchived = true) else it
        }
    } else {
        restored
    }
    val keptIds = kept.map { it.id }.toSet()
    return kept + defaultCategories.filter { it.id !in keptIds }
}
