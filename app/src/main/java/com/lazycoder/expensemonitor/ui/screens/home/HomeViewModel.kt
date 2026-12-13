package com.lazycoder.expensemonitor.ui.screens.home

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lazycoder.expensemonitor.data.local.entity.Category
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import com.lazycoder.expensemonitor.data.local.entity.Debt
import com.lazycoder.expensemonitor.data.local.entity.DebtDirection
import com.lazycoder.expensemonitor.data.local.entity.Loan
import com.lazycoder.expensemonitor.data.local.entity.LoanType
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import com.lazycoder.expensemonitor.data.local.entity.remainingAmount
import com.lazycoder.expensemonitor.data.preferences.UserPreferencesRepository
import com.lazycoder.expensemonitor.data.repository.CategoryRepository
import com.lazycoder.expensemonitor.data.repository.ChitFundRepository
import com.lazycoder.expensemonitor.data.repository.DebtRepository
import com.lazycoder.expensemonitor.data.repository.LoanRepository
import com.lazycoder.expensemonitor.data.repository.TransactionRepository
import com.lazycoder.expensemonitor.domain.BudgetPeriod
import com.lazycoder.expensemonitor.domain.InstallmentScheduler
import com.lazycoder.expensemonitor.domain.ReportGranularity
import com.lazycoder.expensemonitor.domain.ReportPeriod
import com.lazycoder.expensemonitor.domain.dueDateFor
import com.lazycoder.expensemonitor.domain.dueThisMonth
import com.lazycoder.expensemonitor.domain.nextDueContribution
import com.lazycoder.expensemonitor.domain.nextDueInstallment
import com.lazycoder.expensemonitor.profile.ProfilePhotoStorage
import com.lazycoder.expensemonitor.util.initialsFor
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Calendar
import java.util.Date
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import com.lazycoder.expensemonitor.domain.isInstallmentPayment
import com.lazycoder.expensemonitor.domain.isSpending
import com.lazycoder.expensemonitor.domain.periodSummary

data class HomeUiState(
    val greetingPrefix: String = "Good morning",
    val displayName: String? = null,
    val initials: String? = null,
    val photo: Bitmap? = null,
    val netBalance: Double = 0.0,
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val spentToday: Double = 0.0,
    val spentTodayCount: Int = 0,
    val hasLoans: Boolean = false,
    val hasCreditCards: Boolean = false,
    val hasChitFunds: Boolean = false,
    val loanDue: Double = 0.0,
    val loanPaid: Double = 0.0,
    val creditCardDue: Double = 0.0,
    val creditCardPaid: Double = 0.0,
    val chitFundDue: Double = 0.0,
    val chitFundPaid: Double = 0.0,
    val debtsTabEnabled: Boolean = false,
    val owedToMeTotal: Double = 0.0,
    val owedByMeTotal: Double = 0.0,
    val cardNetBalanceEnabled: Boolean = true,
    val cardSpentTodayEnabled: Boolean = true,
    val cardEmiChitEnabled: Boolean = true,
    val cardDebtsEnabled: Boolean = true,
    val cardTodayVsAverageEnabled: Boolean = true,
    val cardTopCategoryEnabled: Boolean = true,
    val cardUpcomingDueEnabled: Boolean = true,
    val cardBudgetPaceEnabled: Boolean = true,
    val dailyAverageExpense: Double = 0.0,
    val topCategoryName: String? = null,
    val topCategoryIcon: String? = null,
    val topCategoryAmount: Double = 0.0,
    // Null when last month has no spend in this category to compare against.
    val topCategoryTrendPercent: Double? = null,
    val upcomingDueName: String? = null,
    val upcomingDueAmount: Double = 0.0,
    val upcomingDueDaysAway: Int? = null,
    val hasBudgetPlan: Boolean = false,
    val budgetSpent: Double = 0.0,
    val budgetTotal: Double = 0.0,
    val budgetFraction: Float = 0f
) {
    val greetingName: String get() = displayName ?: "Welcome"
}

private data class HomeData(
    val transactions: List<Transaction>,
    val loans: List<Loan>,
    val chitFunds: List<ChitFund>,
    val debts: List<Debt>,
    val categories: List<Category>
)

private data class HomeSettings(val debtsTabEnabled: Boolean, val displayName: String?, val budgetPeriod: BudgetPeriod?)

private data class HomeCardTogglesA(val netBalance: Boolean, val spentToday: Boolean, val emiChit: Boolean, val debts: Boolean)

private data class HomeCardTogglesB(
    val todayVsAverage: Boolean,
    val topCategory: Boolean,
    val upcomingDue: Boolean,
    val budgetPace: Boolean
)

private data class HomeCardToggles(val a: HomeCardTogglesA, val b: HomeCardTogglesB)

@HiltViewModel
class HomeViewModel @Inject constructor(
    transactionRepository: TransactionRepository,
    loanRepository: LoanRepository,
    chitFundRepository: ChitFundRepository,
    debtRepository: DebtRepository,
    categoryRepository: CategoryRepository,
    userPreferencesRepository: UserPreferencesRepository,
    private val profilePhotoStorage: ProfilePhotoStorage
) : ViewModel() {

    // Bumped whenever Home re-enters composition (see onScreenEntered) — the photo lives
    // in a plain file, not a Flow, so this forces a fresh disk read, matching spec's
    // "refreshed whenever returning from Profile to Home" rule.
    private val _photoRefreshTrigger = MutableStateFlow(0)

    val uiState: StateFlow<HomeUiState> = combine(
        combine(
            transactionRepository.observeAll(),
            loanRepository.observeAll(),
            chitFundRepository.observeAll(),
            debtRepository.observeAll(),
            categoryRepository.observeAll(),
            ::HomeData
        ),
        combine(
            userPreferencesRepository.debtsTabEnabled,
            userPreferencesRepository.displayName,
            userPreferencesRepository.budgetPeriod,
            ::HomeSettings
        ),
        combine(
            combine(
                userPreferencesRepository.homeCardNetBalanceEnabled,
                userPreferencesRepository.homeCardSpentTodayEnabled,
                userPreferencesRepository.homeCardEmiChitEnabled,
                userPreferencesRepository.homeCardDebtsEnabled,
                ::HomeCardTogglesA
            ),
            combine(
                userPreferencesRepository.homeCardTodayVsAverageEnabled,
                userPreferencesRepository.homeCardTopCategoryEnabled,
                userPreferencesRepository.homeCardUpcomingDueEnabled,
                userPreferencesRepository.homeCardBudgetPaceEnabled,
                ::HomeCardTogglesB
            ),
            ::HomeCardToggles
        ),
        _photoRefreshTrigger
    ) { data, settings, toggles, _ ->
        buildState(
            data.transactions,
            data.loans,
            data.chitFunds,
            data.debts,
            data.categories,
            settings.debtsTabEnabled,
            settings.displayName,
            settings.budgetPeriod,
            toggles
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(greetingPrefix = currentGreetingPrefix())
    )

    fun onScreenEntered() {
        _photoRefreshTrigger.value++
    }

    private suspend fun buildState(
        transactions: List<Transaction>,
        loans: List<Loan>,
        chitFunds: List<ChitFund>,
        debts: List<Debt>,
        categories: List<Category>,
        debtsTabEnabled: Boolean,
        displayName: String?,
        budgetPeriod: BudgetPeriod?,
        toggles: HomeCardToggles
    ): HomeUiState {
        // Scoped to the real current calendar month — a deliberate deviation from
        // spec's original "all transactions ever" wording for this card, chosen so the
        // numbers reflect this month's activity rather than being diluted/inflated by
        // backdated setup transactions (e.g. EMI history entered with past dates).
        val currentMonth = ReportPeriod.rangeFor(ReportGranularity.MONTH, Date())
        val currentMonthTransactions = transactions.filter { it.date >= currentMonth.start && it.date < currentMonth.endExclusive }
        val summary = currentMonthTransactions.periodSummary()
        val totalIncome = summary.earned
        val totalExpense = summary.spent

        // Expense-only, matching Calendar's day-wise totals — the real current calendar
        // day, independent of currentMonth above (which is a full-month range).
        val today = Calendar.getInstance()
        val todayExpenseTransactions = transactions.filter {
            it.isSpending &&
                Calendar.getInstance().apply { time = it.date }.let { c ->
                    c.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR) &&
                        c.get(Calendar.YEAR) == today.get(Calendar.YEAR)
                }
        }

        val plainLoans = loans.filter { it.type == LoanType.LOAN }
        val creditCards = loans.filter { it.type == LoanType.CREDIT_CARD }
        val unsettledDebts = debts.filterNot { it.isSettled }

        // "Paid" is what actually got paid *this month* — read from the linked
        // Transaction's own date (the real paid date, set by MarkInstallmentPaidUseCase)
        // rather than paidInstallments.size * installmentAmount, which was an all-time,
        // penalty-blind approximation. The linked Transaction's amount already includes
        // any penalty, so this is also more accurate, not just more narrowly scoped.
        val loanById = loans.associateBy { it.id }
        val linkedLoanTransactionsThisMonth = currentMonthTransactions
            .filter { it.linkedLoanId != null && it.isInstallmentPayment }
        val loanPaidThisMonth = linkedLoanTransactionsThisMonth
            .filter { loanById[it.linkedLoanId]?.type == LoanType.LOAN }
            .sumOf { it.amount }
        val creditCardPaidThisMonth = linkedLoanTransactionsThisMonth
            .filter { loanById[it.linkedLoanId]?.type == LoanType.CREDIT_CARD }
            .sumOf { it.amount }
        val chitFundPaidThisMonth = currentMonthTransactions
            .filter { it.linkedChitFundId != null }
            .sumOf { it.amount }

        // Days elapsed so far this month (at least 1) — divisor for the "today vs.
        // average" comparison, so a mid-month average isn't diluted by future days.
        val dayOfMonth = today.get(Calendar.DAY_OF_MONTH)
        val dailyAverageExpense = if (dayOfMonth > 0) totalExpense / dayOfMonth else 0.0

        val categoryIconByName = categories.associate { it.name to it.icon }
        val expenseByCategoryThisMonth = currentMonthTransactions
            .filter { it.isSpending }
            .groupBy { it.category }
            .mapValues { (_, txns) -> txns.sumOf { it.amount } }
        val topCategoryEntry = expenseByCategoryThisMonth.maxByOrNull { it.value }
        val previousMonthAmountForTopCategory = topCategoryEntry?.let { (name, _) ->
            transactions
                .filter {
                    it.isSpending && it.category == name &&
                        it.date >= currentMonth.previousStart && it.date < currentMonth.previousEndExclusive
                }
                .sumOf { it.amount }
        } ?: 0.0
        val topCategoryTrendPercent = if (topCategoryEntry != null && previousMonthAmountForTopCategory > 0) {
            ((topCategoryEntry.value - previousMonthAmountForTopCategory) / previousMonthAmountForTopCategory) * 100.0
        } else {
            null
        }

        // Soonest not-yet-paid installment across every loan, credit card, and chit
        // fund — "Upcoming Due" only ever shows the single closest one, not a full list.
        val startOfToday = startOfDay(Date())
        data class UpcomingCandidate(val name: String, val amount: Double, val dueDate: Date)
        val loanCandidates = loans.mapNotNull { loan ->
            val next = loan.nextDueInstallment ?: return@mapNotNull null
            UpcomingCandidate(loan.name, loan.installmentAmount, InstallmentScheduler.dueDate(loan.startDate, next))
        }
        val chitFundCandidates = chitFunds.mapNotNull { chitFund ->
            val next = chitFund.nextDueContribution ?: return@mapNotNull null
            UpcomingCandidate(chitFund.name, chitFund.monthlyContribution, chitFund.dueDateFor(next))
        }
        val upcoming = (loanCandidates + chitFundCandidates).minByOrNull { it.dueDate }

        val budgetedCategories = categories.filter { it.type == CategoryType.EXPENSE && !it.isArchived && it.budgetAmount != null }
        val hasBudgetPlan = budgetPeriod != null && budgetedCategories.isNotEmpty()
        val budgetRange = if (budgetPeriod == BudgetPeriod.YEAR) {
            ReportPeriod.rangeFor(ReportGranularity.YEAR, Date())
        } else {
            currentMonth
        }
        val budgetPeriodTransactions = if (budgetRange === currentMonth) {
            currentMonthTransactions
        } else {
            transactions.filter { it.date >= budgetRange.start && it.date < budgetRange.endExclusive }
        }
        val spentByBudgetedCategory = budgetPeriodTransactions
            .filter { it.isSpending }
            .groupBy { it.category }
            .mapValues { (_, txns) -> txns.sumOf { it.amount } }
        val budgetSpent = budgetedCategories.sumOf { spentByBudgetedCategory[it.name] ?: 0.0 }
        val budgetTotal = budgetedCategories.sumOf { it.budgetAmount ?: 0.0 }
        val budgetFraction = if (budgetTotal > 0) (budgetSpent / budgetTotal).toFloat() else 0f

        return HomeUiState(
            greetingPrefix = currentGreetingPrefix(),
            displayName = displayName,
            initials = initialsFor(displayName),
            photo = profilePhotoStorage.loadPhoto(),
            netBalance = summary.left,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            spentToday = todayExpenseTransactions.sumOf { it.amount },
            spentTodayCount = todayExpenseTransactions.size,
            hasLoans = plainLoans.isNotEmpty(),
            hasCreditCards = creditCards.isNotEmpty(),
            hasChitFunds = chitFunds.isNotEmpty(),
            loanDue = plainLoans.sumOf { it.dueThisMonth },
            loanPaid = loanPaidThisMonth,
            creditCardDue = creditCards.sumOf { it.dueThisMonth },
            creditCardPaid = creditCardPaidThisMonth,
            chitFundDue = chitFunds.sumOf { it.dueThisMonth },
            chitFundPaid = chitFundPaidThisMonth,
            debtsTabEnabled = debtsTabEnabled,
            owedToMeTotal = unsettledDebts.filter { it.direction == DebtDirection.OWED_TO_ME }.sumOf { it.remainingAmount },
            owedByMeTotal = unsettledDebts.filter { it.direction == DebtDirection.OWED_BY_ME }.sumOf { it.remainingAmount },
            cardNetBalanceEnabled = toggles.a.netBalance,
            cardSpentTodayEnabled = toggles.a.spentToday,
            cardEmiChitEnabled = toggles.a.emiChit,
            cardDebtsEnabled = toggles.a.debts,
            cardTodayVsAverageEnabled = toggles.b.todayVsAverage,
            cardTopCategoryEnabled = toggles.b.topCategory,
            cardUpcomingDueEnabled = toggles.b.upcomingDue,
            cardBudgetPaceEnabled = toggles.b.budgetPace,
            dailyAverageExpense = dailyAverageExpense,
            topCategoryName = topCategoryEntry?.key,
            topCategoryIcon = topCategoryEntry?.key?.let { categoryIconByName[it] },
            topCategoryAmount = topCategoryEntry?.value ?: 0.0,
            topCategoryTrendPercent = topCategoryTrendPercent,
            upcomingDueName = upcoming?.name,
            upcomingDueAmount = upcoming?.amount ?: 0.0,
            upcomingDueDaysAway = upcoming?.let { ((startOfDay(it.dueDate).time - startOfToday.time) / DAY_MILLIS).toInt() },
            hasBudgetPlan = hasBudgetPlan,
            budgetSpent = budgetSpent,
            budgetTotal = budgetTotal,
            budgetFraction = budgetFraction
        )
    }
}

private fun currentGreetingPrefix(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "Good morning"
        hour < 17 -> "Good afternoon"
        else -> "Good evening"
    }
}

private const val DAY_MILLIS = 86_400_000L

private fun startOfDay(date: Date): Date = Calendar.getInstance().apply {
    time = date
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.time
