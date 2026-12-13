package com.lazycoder.expensemonitor.ui.screens.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lazycoder.expensemonitor.data.local.entity.Category
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import com.lazycoder.expensemonitor.data.repository.CategoryRepository
import com.lazycoder.expensemonitor.data.repository.TransactionRepository
import com.lazycoder.expensemonitor.domain.selectableMainCategories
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
    val categories: List<Category> = emptyList()
)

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
        ManageCategoriesUiState(
            type = type,
            categories = categories.selectableMainCategories(type)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ManageCategoriesUiState())

    fun onTypeSelected(type: CategoryType) {
        _type.value = type
    }

    fun addCategory(name: String, icon: String, description: String? = null) {
        viewModelScope.launch {
            categoryRepository.add(
                Category(
                    id = UUID.randomUUID().toString(),
                    name = name.trim(),
                    icon = icon,
                    type = uiState.value.type,
                    description = description
                )
            )
        }
    }

    /** Renaming (or just re-iconing) cascades to every existing Transaction whose
     * denormalized `category` field matches the category's old name — set to the new
     * name/icon, since Transaction.category is a copy, not a foreign key (spec §4/§5.5).
     * Deleting deliberately does not cascade. Description is category-only, never
     * denormalized onto Transaction, so it never needs a cascade. */
    fun editCategory(category: Category, newName: String, newIcon: String, newDescription: String? = null) {
        val trimmedName = newName.trim()
        viewModelScope.launch {
            categoryRepository.update(category.copy(name = trimmedName, icon = newIcon, description = newDescription))
            if (trimmedName != category.name || newIcon != category.icon) {
                transactionRepository.fetchAll()
                    .filter { it.category == category.name }
                    .forEach { transaction ->
                        transactionRepository.update(transaction.copy(category = trimmedName, categoryIcon = newIcon))
                    }
            }
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch { categoryRepository.delete(category) }
    }
}
