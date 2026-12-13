package com.lazycoder.expensemonitor.ui.screens.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lazycoder.expensemonitor.data.local.entity.Category
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import com.lazycoder.expensemonitor.data.preferences.UserPreferencesRepository
import com.lazycoder.expensemonitor.data.repository.CategoryRepository
import com.lazycoder.expensemonitor.data.repository.TransactionRepository
import com.lazycoder.expensemonitor.domain.BudgetPeriod
import com.lazycoder.expensemonitor.domain.ReportGranularity
import com.lazycoder.expensemonitor.domain.ReportPeriod
import com.lazycoder.expensemonitor.domain.selectableMainCategories
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Date
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import com.lazycoder.expensemonitor.domain.isSpending

data class BudgetCategoryProgress(val category: Category, val spent: Double, val budget: Double?)

data class BudgetProgressUiState(
    val period: BudgetPeriod = BudgetPeriod.MONTH,
    val periodLabel: String = "",
    val totalSpent: Double = 0.0,
    val totalBudget: Double = 0.0,
    val fraction: Float = 0f,
    val isOverBudget: Boolean = false,
    val categoryProgress: List<BudgetCategoryProgress> = emptyList()
)

/** Always scoped to the real current calendar month/year — same "always the real
 * current period, independent of browsed period" principle Phase 5's Burden Ratio and
 * Phase 6's dueThisMonth already established, per spec §5.10. */
@HiltViewModel
class BudgetProgressViewModel @Inject constructor(
    userPreferencesRepository: UserPreferencesRepository,
    categoryRepository: CategoryRepository,
    transactionRepository: TransactionRepository
) : ViewModel() {

    val uiState: StateFlow<BudgetProgressUiState> = combine(
        userPreferencesRepository.budgetPeriod,
        categoryRepository.observeAll(),
        transactionRepository.observeAll()
    ) { period, categories, transactions ->
        buildState(period ?: BudgetPeriod.MONTH, categories, transactions)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BudgetProgressUiState())

    private fun buildState(period: BudgetPeriod, categories: List<Category>, transactions: List<Transaction>): BudgetProgressUiState {
        val granularity = if (period == BudgetPeriod.YEAR) ReportGranularity.YEAR else ReportGranularity.MONTH
        val range = ReportPeriod.rangeFor(granularity, Date())

        val spentByCategory = transactions
            .filter { it.isSpending && it.date >= range.start && it.date < range.endExclusive }
            .groupBy { it.category }
            .mapValues { (_, txns) -> txns.sumOf { it.amount } }

        val expenseCategories = categories.selectableMainCategories(CategoryType.EXPENSE).sortedBy { it.name }
        val budgetedCategories = expenseCategories.filter { it.budgetAmount != null }

        val totalSpent = budgetedCategories.sumOf { spentByCategory[it.name] ?: 0.0 }
        val totalBudget = budgetedCategories.sumOf { it.budgetAmount ?: 0.0 }
        val fraction = if (totalBudget > 0) (totalSpent / totalBudget).toFloat() else 0f

        val categoryProgress = expenseCategories.map { category ->
            BudgetCategoryProgress(
                category = category,
                spent = spentByCategory[category.name] ?: 0.0,
                budget = category.budgetAmount
            )
        }

        return BudgetProgressUiState(
            period = period,
            periodLabel = range.label,
            totalSpent = totalSpent,
            totalBudget = totalBudget,
            fraction = fraction,
            isOverBudget = totalBudget > 0 && totalSpent > totalBudget,
            categoryProgress = categoryProgress
        )
    }
}
