package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.CategoryIds
import com.lazycoder.expensemonitor.data.local.defaultCategories
import com.lazycoder.expensemonitor.data.local.entity.Category
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import java.util.UUID

private val defaultOrder = defaultCategories.withIndex().associate { (index, category) -> category.id to index }

/** Built-in categories in their designed order, then the user's own in the order added. */
private fun List<Category>.inDisplayOrder() = sortedBy { defaultOrder[it.id] ?: Int.MAX_VALUE }

fun List<Category>.subcategoriesOf(mainId: String): List<Category> =
    filter { it.parentId == mainId && !it.isArchived }.inDisplayOrder()

/** One block of the Manage Categories grid. [canAdd] adds under [addParentId], where a null
 * parent means a new income category. */
data class CategorySection(
    val title: String,
    val categories: List<Category>,
    val subtitle: String? = null,
    val canAdd: Boolean = false,
    val addParentId: String? = null
)

fun manageSections(categories: List<Category>, type: CategoryType): List<CategorySection> {
    val borrowAndLend = CategorySection(
        title = "Borrowing & lending",
        subtitle = "Automatic, from the Debts section",
        categories = categories.subcategoriesOf(CategoryIds.BORROW_LEND).filter { it.type == type }
    )
    val mains = categories.selectableMainCategories(type).inDisplayOrder()
    if (type == CategoryType.INCOME) {
        return listOf(CategorySection("Income", mains, canAdd = true), borrowAndLend)
    }
    return listOf(
        CategorySection("Everyday", mains.filter { it.id != CategoryIds.LOANS_SAVINGS }),
        CategorySection(
            title = "Loans, chits & savings",
            categories = categories.subcategoriesOf(CategoryIds.LOANS_SAVINGS),
            canAdd = true,
            addParentId = CategoryIds.LOANS_SAVINGS
        ),
        borrowAndLend
    )
}

/** Names must be unique among the visible categories that sit side by side. */
fun List<Category>.isNameTaken(name: String, parentId: String?, type: CategoryType, excludingId: String? = null): Boolean =
    any {
        !it.isArchived && it.id != excludingId && it.parentId == parentId && it.type == type &&
            it.name.equals(name.trim(), ignoreCase = true)
    }

/** The row to save for a new category. Re-adding a deleted subcategory brings the same row
 * back instead of creating a twin; its id is then already in the list. */
fun List<Category>.newOrRestored(
    name: String, icon: String, description: String?, parentId: String?, type: CategoryType
): Category {
    val trimmedName = name.trim()
    val deleted = firstOrNull {
        it.isArchived && it.parentId != null && it.parentId == parentId &&
            it.name.equals(trimmedName, ignoreCase = true)
    }
    return deleted?.copy(name = trimmedName, icon = icon, description = description, isArchived = false)
        ?: Category(
            id = UUID.randomUUID().toString(),
            name = trimmedName,
            icon = icon,
            type = type,
            description = description,
            parentId = parentId
        )
}

/** Entries whose copied name and icon must follow a renamed category. Income categories
 * carried over from before two levels also own same-named entries that have no id. */
fun entriesAfterRename(transactions: List<Transaction>, category: Category, newName: String, newIcon: String): List<Transaction> {
    val ownsOldEntries = category.type == CategoryType.INCOME && category.parentId == null
    return transactions
        .filter {
            it.categoryId == category.id ||
                (ownsOldEntries && it.categoryId == null && it.type == category.type && it.category == category.name)
        }
        .map { it.copy(category = newName, categoryIcon = newIcon) }
}

/** Entries of a deleted subcategory move up to its main category. */
fun entriesAfterDelete(transactions: List<Transaction>, deleted: Category, main: Category): List<Transaction> =
    transactions
        .filter { it.categoryId == deleted.id }
        .map { it.copy(category = main.name, categoryIcon = main.icon, categoryId = main.id) }
