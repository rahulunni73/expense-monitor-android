package com.lazycoder.expensemonitor.ui.screens.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lazycoder.expensemonitor.data.local.entity.Category
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import com.lazycoder.expensemonitor.data.preferences.UserPreferencesRepository
import com.lazycoder.expensemonitor.data.repository.CategoryRepository
import com.lazycoder.expensemonitor.domain.BudgetPeriod
import com.lazycoder.expensemonitor.domain.selectableMainCategories
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BudgetCategoryAmount(val category: Category, val amountText: String)

data class BudgetSetupUiState(
    val period: BudgetPeriod = BudgetPeriod.MONTH,
    val categoryAmounts: List<BudgetCategoryAmount> = emptyList(),
    val isLoaded: Boolean = false
)

@HiltViewModel
class BudgetSetupViewModel @Inject constructor(
    private val categoryRepository: CategoryRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BudgetSetupUiState())
    val uiState: StateFlow<BudgetSetupUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val existingPeriod = userPreferencesRepository.budgetPeriod.first() ?: BudgetPeriod.MONTH
            val expenseCategories = categoryRepository.fetchAll()
                .selectableMainCategories(CategoryType.EXPENSE)
                .sortedBy { it.name }
            _uiState.value = BudgetSetupUiState(
                period = existingPeriod,
                categoryAmounts = expenseCategories.map { category ->
                    BudgetCategoryAmount(category, category.budgetAmount?.let(::formatAmount) ?: "")
                },
                isLoaded = true
            )
        }
    }

    fun onPeriodSelected(period: BudgetPeriod) {
        _uiState.update { it.copy(period = period) }
    }

    fun onAmountChanged(categoryId: String, text: String) {
        val filtered = text.filterToAmount()
        _uiState.update { state ->
            state.copy(
                categoryAmounts = state.categoryAmounts.map {
                    if (it.category.id == categoryId) it.copy(amountText = filtered) else it
                }
            )
        }
    }

    /** Blank field clears that category's budget — persists the chosen period globally
     * and each category's amount individually. */
    fun save(onDone: () -> Unit) {
        val state = _uiState.value
        viewModelScope.launch {
            userPreferencesRepository.setBudgetPeriod(state.period)
            state.categoryAmounts.forEach { entry ->
                val amount = entry.amountText.toDoubleOrNull()
                if (amount != entry.category.budgetAmount) {
                    categoryRepository.update(entry.category.copy(budgetAmount = amount))
                }
            }
            onDone()
        }
    }
}

private fun String.filterToAmount(): String {
    val result = StringBuilder()
    var seenDot = false
    for (char in this) {
        when {
            char.isDigit() -> result.append(char)
            char == '.' && !seenDot -> {
                result.append(char)
                seenDot = true
            }
        }
    }
    return result.toString()
}

private fun formatAmount(amount: Double): String =
    if (amount == amount.toLong().toDouble()) amount.toLong().toString() else amount.toString()
