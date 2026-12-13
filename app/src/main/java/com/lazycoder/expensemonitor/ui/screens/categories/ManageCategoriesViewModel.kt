package com.lazycoder.expensemonitor.ui.screens.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lazycoder.expensemonitor.data.local.entity.Category
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import com.lazycoder.expensemonitor.data.repository.CategoryRepository
import com.lazycoder.expensemonitor.data.repository.TransactionRepository
import com.lazycoder.expensemonitor.domain.CategorySection
import com.lazycoder.expensemonitor.domain.entriesAfterDelete
import com.lazycoder.expensemonitor.domain.entriesAfterRename
import com.lazycoder.expensemonitor.domain.isNameTaken
import com.lazycoder.expensemonitor.domain.manageSections
import com.lazycoder.expensemonitor.domain.subcategoriesOf
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ManageCategoriesUiState(
    val type: CategoryType = CategoryType.EXPENSE,
    // Includes archived rows, so a deleted subcategory can be brought back by name.
    val categories: List<Category> = emptyList()
) {
    val sections: List<CategorySection> get() = manageSections(categories, type)
    fun subcategoriesOf(mainId: String): List<Category> = categories.subcategoriesOf(mainId)
    fun isNameTaken(name: String, parentId: String?, type: CategoryType, excludingId: String? = null): Boolean =
        categories.isNameTaken(name, parentId, type, excludingId)
}

@HiltViewModel
class ManageCategoriesViewModel @Inject constructor(
    private val categoryRepository: CategoryRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _type = MutableStateFlow(CategoryType.EXPENSE)

    val uiState: StateFlow<ManageCategoriesUiState> = combine(
        categoryRepository.observeAll(),
        _type
    ) { categories, type ->
        ManageCategoriesUiState(type = type, categories = categories)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ManageCategoriesUiState())

    fun onTypeSelected(type: CategoryType) {
        _type.value = type
    }

    /** [parentId] null adds a main (income) category. Re-adding a deleted subcategory
     * brings the same row back instead of creating a twin. */
    fun addCategory(name: String, icon: String, description: String?, parentId: String?, type: CategoryType) {
        val trimmedName = name.trim()
        val deleted = uiState.value.categories.firstOrNull {
            it.isArchived && it.parentId == parentId && it.parentId != null && it.name.equals(trimmedName, ignoreCase = true)
        }
        viewModelScope.launch {
            if (deleted != null) {
                categoryRepository.update(
                    deleted.copy(name = trimmedName, icon = icon, description = description, isArchived = false)
                )
            } else {
                categoryRepository.add(
                    Category(
                        id = UUID.randomUUID().toString(),
                        name = trimmedName,
                        icon = icon,
                        type = type,
                        description = description,
                        parentId = parentId
                    )
                )
            }
        }
    }

    /** Transaction.category is a copy of the name, not a foreign key, so a rename is
     * written to the entries too. */
    fun editCategory(category: Category, newName: String, newIcon: String, newDescription: String? = null) {
        val trimmedName = newName.trim()
        viewModelScope.launch {
            categoryRepository.update(category.copy(name = trimmedName, icon = newIcon, description = newDescription))
            if (trimmedName != category.name || newIcon != category.icon) {
                entriesAfterRename(transactionRepository.fetchAll(), category, trimmedName, newIcon)
                    .forEach { transactionRepository.update(it) }
            }
        }
    }

    /** A subcategory is archived, so startup seeding does not add a built-in one again, and
     * its entries move to the main category. A user's own income category is removed and
     * its entries keep their name. */
    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            val main = categoryRepository.fetchAll().firstOrNull { it.id == category.parentId }
            if (main == null) {
                categoryRepository.delete(category)
            } else {
                entriesAfterDelete(transactionRepository.fetchAll(), category, main)
                    .forEach { transactionRepository.update(it) }
                categoryRepository.update(category.copy(isArchived = true))
            }
        }
    }
}
