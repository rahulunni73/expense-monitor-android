package com.lazycoder.expensemonitor.data

import com.lazycoder.expensemonitor.data.preferences.UserPreferencesRepository
import com.lazycoder.expensemonitor.data.repository.CategoryRepository
import com.lazycoder.expensemonitor.data.repository.TransactionRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

private data class CategoryRename(
    val id: String,
    val oldName: String,
    val newName: String,
    val newIcon: String
)

// The 2026-08 taxonomy reorg renamed 7 system-defined categories (same ids, new
// name/icon) to match a more detailed Indian household budgeting breakdown.
// CategoryRepositoryImpl.ensureSeeded() only inserts categories missing by id — it never
// updates an already-seeded row — so an install that seeded the old names needs this
// one-time cascade to rename both the category row and every Transaction whose
// denormalized `category` field still holds the old name (Transaction.category is a
// copy, not a foreign key). Runs exactly once, gated by a persisted flag.
private val categoryRenames = listOf(
    CategoryRename("cat-housing", "Housing & Utilities", "Housing & Shelter", "house.fill"),
    CategoryRename("cat-financial", "Financial & Legal", "Credit & Debt", "creditcard.fill"),
    CategoryRename("cat-food", "Food & Dining", "Groceries & Provisions", "cart.fill"),
    CategoryRename("cat-transport", "Transportation", "Daily Commute", "car.fill"),
    CategoryRename("cat-health", "Health & Fitness", "Healthcare & Wellness", "heart.fill"),
    CategoryRename("cat-education", "Education & Work", "Education & Childcare", "book.fill"),
    CategoryRename("cat-shopping", "Shopping & Personal Care", "Apparel & Personal Care", "bag.fill")
)

@Singleton
class CategoryTaxonomyMigration @Inject constructor(
    private val categoryRepository: CategoryRepository,
    private val transactionRepository: TransactionRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) {
    suspend fun run() {
        renameCategoriesIfNeeded()
        removeStaffSalariesCategoryIfNeeded()
    }

    private suspend fun renameCategoriesIfNeeded() {
        if (userPreferencesRepository.hasMigratedCategoryTaxonomyV1.first()) return

        val categories = categoryRepository.fetchAll().associateBy { it.id }
        for (rename in categoryRenames) {
            val category = categories[rename.id] ?: continue
            if (category.name != rename.oldName) continue

            categoryRepository.update(category.copy(name = rename.newName, icon = rename.newIcon))

            transactionRepository.fetchAll()
                .filter { it.category == rename.oldName }
                .forEach { transaction ->
                    transactionRepository.update(
                        transaction.copy(category = rename.newName, categoryIcon = rename.newIcon)
                    )
                }
        }

        userPreferencesRepository.setHasMigratedCategoryTaxonomyV1(true)
    }

    // "Staff Salaries" (cat-staff-salaries) was removed from the taxonomy right after
    // being added — the user found it unnecessary. renameCategoriesIfNeeded() already ran
    // on any device that saw it (seeding it via ensureSeeded()'s backfill-by-id), so
    // simply deleting it from DefaultCategories.kt wouldn't remove the already-seeded row.
    // Deleting a category never cascades (Transaction.category is a denormalized copy, not
    // a foreign key — same "keeps its existing name/icon" guarantee the delete-confirmation
    // dialog already promises), so this is safe even if a transaction was ever tagged to it.
    private suspend fun removeStaffSalariesCategoryIfNeeded() {
        if (userPreferencesRepository.hasRemovedStaffSalariesCategoryV1.first()) return

        categoryRepository.fetchAll()
            .firstOrNull { it.id == "cat-staff-salaries" }
            ?.let { categoryRepository.delete(it) }

        userPreferencesRepository.setHasRemovedStaffSalariesCategoryV1(true)
    }
}
