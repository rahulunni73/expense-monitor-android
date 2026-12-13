package com.lazycoder.expensemonitor.ui.screens.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lazycoder.expensemonitor.data.local.entity.Category
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import com.lazycoder.expensemonitor.data.repository.CategoryRepository
import com.lazycoder.expensemonitor.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import com.lazycoder.expensemonitor.domain.FilterOptions
import com.lazycoder.expensemonitor.domain.inCategories
import com.lazycoder.expensemonitor.domain.periodSummary
import com.lazycoder.expensemonitor.domain.searchFilterOptions

data class TransactionsUiState(
    val month: Int,
    val year: Int,
    val selectedDay: Int? = null,
    val transactions: List<Transaction> = emptyList(),
    val searchQuery: String = "",
    val typeFilter: CategoryType? = null,
    val categoryFilter: Set<String> = emptySet(),
    val searchAllTime: Boolean = false
) {
    val monthShortLabel: String
        get() {
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            return SimpleDateFormat("MMM", Locale.US).format(calendar.time)
        }

    val headerLabel: String
        get() = when {
            searchAllTime -> "All Time"
            selectedDay != null -> "$selectedDay $monthShortLabel"
            else -> monthShortLabel
        }

    val totalExpense: Double get() = transactions.periodSummary().spent
    val totalIncome: Double get() = transactions.periodSummary().earned
}

private data class CategorySelection(val ids: Set<String>, val selected: List<Category>, val all: List<Category>)

@HiltViewModel
class TransactionsViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    categoryRepository: CategoryRepository
) : ViewModel() {

    private val initialCalendar = Calendar.getInstance()
    private val _selectedMonth = MutableStateFlow(initialCalendar.get(Calendar.MONTH))
    private val _selectedYear = MutableStateFlow(initialCalendar.get(Calendar.YEAR))
    private val _selectedDay = MutableStateFlow<Int?>(null)

    // Applied search/type/category filters — what actually narrows the list. Edited via
    // a separate draft (below) on SearchScreen/SelectCategoriesScreen, only take effect
    // when the user taps Confirm there.
    private val _searchQuery = MutableStateFlow("")
    private val _typeFilter = MutableStateFlow<CategoryType?>(null)
    private val _categoryFilter = MutableStateFlow<Set<String>>(emptySet())
    private val _searchAllTime = MutableStateFlow(false)

    // Draft category selection only — shared between SearchScreen and
    // SelectCategoriesScreen (both resolve this same ViewModel instance via the MainTabs
    // backstack entry) so picking categories on one screen is reflected on the other
    // without result-passing plumbing. Search text and type filter don't need this: they
    // stay local, rememberSaveable state on SearchScreen itself, since nothing else reads
    // or writes them.
    private val _draftCategoryFilter = MutableStateFlow<Set<String>>(emptySet())
    val draftCategoryFilter: StateFlow<Set<String>> = _draftCategoryFilter.asStateFlow()

    val allCategories: StateFlow<List<Category>> = categoryRepository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val filterOptions: StateFlow<Map<CategoryType, FilterOptions>> = combine(
        categoryRepository.observeAll(),
        transactionRepository.observeAll()
    ) { categories, transactions ->
        CategoryType.entries.associateWith { searchFilterOptions(categories, transactions, it) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    // The applied filter (category ids) together with the categories needed to apply it.
    private val categorySelection = combine(_categoryFilter, categoryRepository.observeAll()) { ids, all ->
        CategorySelection(ids, all.filter { it.id in ids }, all)
    }

    /** The selected month's transactions, independent of `_selectedDay` — unlike
     * `periodFilteredTransactions`/`uiState.transactions`, this never narrows to a single
     * day, so CalendarScreen can group it by day to show a day-wise total per cell. Also
     * ignores search/type/category filters, since the calendar should reflect the whole
     * month's real activity, not whatever's currently being browsed/filtered. */
    val monthTransactions: StateFlow<List<Transaction>> = combine(
        transactionRepository.observeAll(),
        _selectedMonth,
        _selectedYear
    ) { transactions, month, year ->
        transactions.filter { transaction ->
            val calendar = Calendar.getInstance().apply { time = transaction.date }
            calendar.get(Calendar.MONTH) == month && calendar.get(Calendar.YEAR) == year
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Carries both the full list and the month/day-narrowed list from one subscription to
    // observeAll(), so uiState can pick between them per _searchAllTime without observing
    // the repository Flow twice.
    private data class ScopedTransactions(val all: List<Transaction>, val periodFiltered: List<Transaction>)

    private val scopedTransactions: Flow<ScopedTransactions> = combine(
        transactionRepository.observeAll(),
        _selectedMonth,
        _selectedYear,
        _selectedDay
    ) { transactions, month, year, day ->
        val periodFiltered = transactions.filter { transaction ->
            val calendar = Calendar.getInstance().apply { time = transaction.date }
            val monthYearMatches = calendar.get(Calendar.MONTH) == month && calendar.get(Calendar.YEAR) == year
            if (day != null) {
                monthYearMatches && calendar.get(Calendar.DAY_OF_MONTH) == day
            } else {
                monthYearMatches
            }
        }
        ScopedTransactions(all = transactions, periodFiltered = periodFiltered)
    }

    val uiState: StateFlow<TransactionsUiState> = combine(
        scopedTransactions,
        _searchQuery,
        _typeFilter,
        categorySelection,
        _searchAllTime
    ) { scoped, query, type, selection, allTime ->
        val scopeBase = if (allTime) scoped.all else scoped.periodFiltered
        val filtered = scopeBase.filter { transaction ->
            val matchesQuery = query.isBlank() || transaction.title.contains(query, ignoreCase = true)
            val matchesType = type == null || transaction.type == type
            matchesQuery && matchesType
        }.let { matches ->
            if (selection.ids.isEmpty()) matches else matches.inCategories(selection.selected, selection.all)
        }.sortedByDescending { it.date }
        TransactionsUiState(
            month = _selectedMonth.value,
            year = _selectedYear.value,
            selectedDay = _selectedDay.value,
            transactions = filtered,
            searchQuery = query,
            typeFilter = type,
            categoryFilter = selection.ids,
            searchAllTime = allTime
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TransactionsUiState(
            month = initialCalendar.get(Calendar.MONTH),
            year = initialCalendar.get(Calendar.YEAR)
        )
    )

    fun onMonthSelected(month: Int, year: Int) {
        _selectedMonth.value = month
        _selectedYear.value = year
        _selectedDay.value = null
        // Picking a specific month is a clear signal to narrow back down out of an
        // all-time search, the same way it already clears the day filter above.
        _searchAllTime.value = false
    }

    fun onDaySelected(day: Int) {
        _selectedDay.value = day
    }

    /** Resets back to viewing the whole month — the only way to get back to that state
     * once a day is selected was previously to reopen the month/year picker (which
     * resets the day as a side effect) or navigate away to Calendar; this gives the
     * header's own "x" a direct path with no dialog. */
    fun clearDayFilter() {
        _selectedDay.value = null
    }

    /** Call when the user opens SearchScreen, so the draft category selection starts
     * from whatever's currently applied rather than a stale value left from a previous,
     * cancelled editing session. */
    fun onSearchScreenEntered() {
        _draftCategoryFilter.value = _categoryFilter.value
    }

    fun onDraftCategoryToggled(categoryId: String) {
        _draftCategoryFilter.update { current ->
            if (categoryId in current) current - categoryId else current + categoryId
        }
    }

    fun onDraftCategoryFilterReset() {
        _draftCategoryFilter.value = emptySet()
    }

    fun applyFilters(searchQuery: String, typeFilter: CategoryType?, searchAllTime: Boolean) {
        _searchQuery.value = searchQuery
        _typeFilter.value = typeFilter
        _categoryFilter.value = _draftCategoryFilter.value
        _searchAllTime.value = searchAllTime
    }
}
