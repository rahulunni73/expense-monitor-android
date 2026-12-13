package com.lazycoder.expensemonitor.ui.screens.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lazycoder.expensemonitor.data.local.entity.Category
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import com.lazycoder.expensemonitor.data.local.entity.Loan
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import com.lazycoder.expensemonitor.data.repository.CategoryRepository
import com.lazycoder.expensemonitor.data.repository.ChitFundRepository
import com.lazycoder.expensemonitor.data.repository.LoanRepository
import com.lazycoder.expensemonitor.data.repository.TransactionRepository
import com.lazycoder.expensemonitor.domain.ReportGranularity
import com.lazycoder.expensemonitor.domain.dueThisMonth
import com.lazycoder.expensemonitor.domain.ReportPeriod
import com.lazycoder.expensemonitor.domain.ReportPeriodRange
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class TrendBucket(val label: String, val amount: Double, val start: Date, val endExclusive: Date)

data class BreakdownSlice(val categoryName: String, val icon: String, val amount: Double, val fraction: Float)

data class ReportsUiState(
    val granularity: ReportGranularity = ReportGranularity.MONTH,
    val periodLabel: String = "",
    val netBalance: Double = 0.0,
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val comparisonText: String? = null,
    val trendBuckets: List<TrendBucket> = emptyList(),
    val breakdownSlices: List<BreakdownSlice> = emptyList(),
    val burdenRatioText: String = "N/A",
    val burdenRatioFraction: Float? = null,
    val hasBudgetPlan: Boolean = false,
    // Expense drill-down (tap a trend bar / breakdown category) filters this list rather
    // than re-querying — it's exactly the same set of transactions the totals above are
    // already computed from.
    val periodTransactions: List<Transaction> = emptyList()
)

private data class ReportsData(
    val transactions: List<Transaction>,
    val loans: List<Loan>,
    val chitFunds: List<ChitFund>,
    val categories: List<Category>
)

@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val loanRepository: LoanRepository,
    private val chitFundRepository: ChitFundRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _granularity = MutableStateFlow(ReportGranularity.MONTH)
    private val _anchor = MutableStateFlow(Date())

    // Only meaningful when granularity == CUSTOM — null means "Custom selected but no
    // range picked yet" (the "Select date range" prompt state).
    private val _customRange = MutableStateFlow<Pair<Date, Date>?>(null)

    val uiState: StateFlow<ReportsUiState> = combine(
        combine(
            transactionRepository.observeAll(),
            loanRepository.observeAll(),
            chitFundRepository.observeAll(),
            categoryRepository.observeAll(),
            ::ReportsData
        ),
        _granularity,
        _anchor,
        _customRange
    ) { data, granularity, anchor, customRange ->
        buildState(data.transactions, data.loans, data.chitFunds, data.categories, granularity, anchor, customRange)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReportsUiState())

    fun onGranularitySelected(granularity: ReportGranularity) {
        if (granularity != ReportGranularity.CUSTOM) {
            _anchor.value = Date()
        }
        _granularity.value = granularity
    }

    fun onCustomRangeSelected(start: Date, end: Date) {
        _customRange.value = start to end
    }

    fun onPreviousPeriod() {
        if (_granularity.value == ReportGranularity.CUSTOM) return
        val range = ReportPeriod.rangeFor(_granularity.value, _anchor.value)
        _anchor.value = range.previousAnchor
    }

    fun onNextPeriod() {
        if (_granularity.value == ReportGranularity.CUSTOM) return
        val range = ReportPeriod.rangeFor(_granularity.value, _anchor.value)
        _anchor.value = range.nextAnchor
    }

    private fun buildState(
        transactions: List<Transaction>,
        loans: List<Loan>,
        chitFunds: List<ChitFund>,
        categories: List<Category>,
        granularity: ReportGranularity,
        anchor: Date,
        customRange: Pair<Date, Date>?
    ): ReportsUiState {
        val range = if (granularity == ReportGranularity.CUSTOM) {
            customRange?.let { (start, end) -> ReportPeriod.rangeForCustom(start, end) }
        } else {
            ReportPeriod.rangeFor(granularity, anchor)
        }
        if (range == null) {
            // Custom selected but nothing picked yet — matches iOS's empty "Select date
            // range" state rather than showing stale/misleading totals.
            return ReportsUiState(
                granularity = granularity,
                periodLabel = "Select date range",
                hasBudgetPlan = categories.any { !it.isArchived && it.budgetAmount != null }
            )
        }
        val periodTransactions = transactions.filter { it.date >= range.start && it.date < range.endExclusive }
        val totalIncome = periodTransactions.filter { it.type == CategoryType.INCOME }.sumOf { it.amount }
        val totalExpense = periodTransactions.filter { it.type == CategoryType.EXPENSE }.sumOf { it.amount }

        val previousExpense = transactions
            .filter { it.type == CategoryType.EXPENSE && it.date >= range.previousStart && it.date < range.previousEndExclusive }
            .sumOf { it.amount }
        val comparisonText = comparisonText(granularity, totalExpense, previousExpense)

        val (burdenText, burdenFraction) = burdenRatio(transactions, loans, chitFunds)

        return ReportsUiState(
            granularity = granularity,
            periodLabel = range.label,
            netBalance = totalIncome - totalExpense,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            comparisonText = comparisonText,
            trendBuckets = trendBuckets(periodTransactions, granularity, range),
            breakdownSlices = breakdownSlices(periodTransactions),
            burdenRatioText = burdenText,
            burdenRatioFraction = burdenFraction,
            hasBudgetPlan = categories.any { !it.isArchived && it.budgetAmount != null },
            periodTransactions = periodTransactions
        )
    }

    private fun comparisonText(granularity: ReportGranularity, current: Double, previous: Double): String? {
        if (previous <= 0.0) return null
        val periodNoun = when (granularity) {
            ReportGranularity.WEEK -> "last week"
            ReportGranularity.MONTH -> "last month"
            ReportGranularity.YEAR -> "last year"
            ReportGranularity.CUSTOM -> "the previous period"
        }
        val diff = current - previous
        val formattedDiff = com.lazycoder.expensemonitor.util.CurrencyFormatter.format(kotlin.math.abs(diff))
        return when {
            diff > 0 -> "$formattedDiff more than $periodNoun"
            diff < 0 -> "$formattedDiff less than $periodNoun"
            else -> "Same as $periodNoun"
        }
    }

    private fun trendBuckets(
        periodTransactions: List<Transaction>,
        granularity: ReportGranularity,
        range: ReportPeriodRange
    ): List<TrendBucket> {
        // A picked Custom range can span anywhere from a day to several years — bucket by
        // day for anything reasonably short (matching Week/Month), else fall back to
        // monthly buckets (matching Year) so a multi-year range doesn't render hundreds
        // of daily bars.
        val customSpanDays = (range.endExclusive.time - range.start.time) / (24 * 60 * 60 * 1000L)
        val customByMonth = customSpanDays > 62
        val addField = when {
            granularity == ReportGranularity.YEAR -> Calendar.MONTH
            granularity == ReportGranularity.CUSTOM && customByMonth -> Calendar.MONTH
            else -> Calendar.DAY_OF_MONTH
        }
        val labelFormat = when (granularity) {
            ReportGranularity.WEEK -> java.text.SimpleDateFormat("EEE", Locale.US)
            ReportGranularity.MONTH -> java.text.SimpleDateFormat("d", Locale.US)
            ReportGranularity.YEAR -> java.text.SimpleDateFormat("MMM", Locale.US)
            ReportGranularity.CUSTOM -> if (customByMonth) {
                java.text.SimpleDateFormat("MMM", Locale.US)
            } else {
                java.text.SimpleDateFormat("d MMM", Locale.US)
            }
        }
        val buckets = mutableListOf<TrendBucket>()
        var cursor = range.start
        while (cursor < range.endExclusive) {
            val next = Calendar.getInstance(Locale.US).apply { time = cursor; add(addField, 1) }.time
            val bucketEnd = if (next > range.endExclusive) range.endExclusive else next
            val amount = periodTransactions
                .filter { it.type == CategoryType.EXPENSE && it.date >= cursor && it.date < bucketEnd }
                .sumOf { it.amount }
            buckets += TrendBucket(labelFormat.format(cursor), amount, cursor, bucketEnd)
            cursor = next
        }
        return buckets
    }

    private fun breakdownSlices(periodTransactions: List<Transaction>): List<BreakdownSlice> {
        val expenses = periodTransactions.filter { it.type == CategoryType.EXPENSE }
        val totalExpense = expenses.sumOf { it.amount }
        if (totalExpense <= 0.0) return emptyList()
        return expenses.groupBy { it.category to it.categoryIcon }
            .map { (key, txns) ->
                val amount = txns.sumOf { it.amount }
                BreakdownSlice(key.first, key.second, amount, (amount / totalExpense).toFloat())
            }
            .sortedByDescending { it.amount }
    }

    /** Always scoped to the real current calendar month, independent of the selected
     * period — a burden ratio for a month the user is merely browsing would be
     * meaningless. */
    private fun burdenRatio(
        transactions: List<Transaction>,
        loans: List<Loan>,
        chitFunds: List<ChitFund>
    ): Pair<String, Float?> {
        val currentMonth = ReportPeriod.rangeFor(ReportGranularity.MONTH, Date())
        val income = transactions
            .filter { it.type == CategoryType.INCOME && it.date >= currentMonth.start && it.date < currentMonth.endExclusive }
            .sumOf { it.amount }
        val totalDue = loans.sumOf { it.dueThisMonth } + chitFunds.sumOf { it.dueThisMonth }
        if (income <= 0.0) return "N/A" to null
        val fraction = (totalDue / income).toFloat()
        return "${(fraction * 100).roundToInt()}%" to fraction
    }
}
