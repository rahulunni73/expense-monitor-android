package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.entity.Category
import com.lazycoder.expensemonitor.data.local.entity.Transaction

/** Entries made on the main category itself, shown beside its subcategories. */
const val NO_SUBCATEGORY = "No subcategory"

data class SubcategoryTotal(val name: String, val amount: Double, val transactions: List<Transaction>)

data class CategoryTotal(
    val name: String,
    val icon: String,
    val amount: Double,
    val transactions: List<Transaction>,
    // Empty when nothing under this category has a subcategory.
    val subcategories: List<SubcategoryTotal>
)

/** Totals under main categories, largest first. Entries from before two levels have no id
 * and stay under their old name. */
fun List<Transaction>.totalsByMainCategory(categories: List<Category>): List<CategoryTotal> {
    val byId = categories.associateBy { it.id }
    fun categoryOf(transaction: Transaction) = transaction.categoryId?.let(byId::get)
    fun mainOf(transaction: Transaction) =
        categoryOf(transaction)?.let { category -> category.parentId?.let(byId::get) ?: category }
    fun subcategoryNameOf(transaction: Transaction) =
        categoryOf(transaction)?.takeIf { it.parentId != null }?.name

    return groupBy { mainOf(it)?.name ?: it.category }
        .map { (name, entries) ->
            val subcategories = if (entries.none { subcategoryNameOf(it) != null }) {
                emptyList()
            } else {
                entries.groupBy { subcategoryNameOf(it) ?: NO_SUBCATEGORY }
                    .map { (subName, subEntries) ->
                        SubcategoryTotal(subName, subEntries.sumOf { it.amount }, subEntries)
                    }
                    .sortedWith(compareBy<SubcategoryTotal> { it.name == NO_SUBCATEGORY }.thenByDescending { it.amount })
            }
            CategoryTotal(
                name = name,
                icon = entries.firstNotNullOfOrNull { mainOf(it)?.icon } ?: entries.first().categoryIcon,
                amount = entries.sumOf { it.amount },
                transactions = entries,
                subcategories = subcategories
            )
        }
        .sortedByDescending { it.amount }
}

/** What has been spent against a category's budget, its subcategories included. */
fun List<Transaction>.spentUnder(category: Category, all: List<Category>): Double =
    filter { it.isSpending }.inCategories(listOf(category), all).sumOf { it.amount }
