package com.lazycoder.expensemonitor.ui.screens.home

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import com.lazycoder.expensemonitor.data.local.entity.Debt
import com.lazycoder.expensemonitor.data.local.entity.DebtDirection
import com.lazycoder.expensemonitor.data.local.entity.Loan
import com.lazycoder.expensemonitor.data.local.entity.LoanType
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import com.lazycoder.expensemonitor.data.local.entity.remainingAmount
import com.lazycoder.expensemonitor.data.preferences.UserPreferencesRepository
import com.lazycoder.expensemonitor.data.repository.ChitFundRepository
import com.lazycoder.expensemonitor.data.repository.DebtRepository
import com.lazycoder.expensemonitor.data.repository.LoanRepository
import com.lazycoder.expensemonitor.data.repository.TransactionRepository
import com.lazycoder.expensemonitor.domain.ReportGranularity
import com.lazycoder.expensemonitor.domain.ReportPeriod
import com.lazycoder.expensemonitor.domain.dueThisMonth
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
    val owedByMeTotal: Double = 0.0
) {
    val greetingName: String get() = displayName ?: "Welcome"
}

private data class HomeData(
    val transactions: List<Transaction>,
    val loans: List<Loan>,
    val chitFunds: List<ChitFund>,
    val debts: List<Debt>
)

private data class HomeSettings(val debtsTabEnabled: Boolean, val displayName: String?)

@HiltViewModel
class HomeViewModel @Inject constructor(
    transactionRepository: TransactionRepository,
    loanRepository: LoanRepository,
    chitFundRepository: ChitFundRepository,
    debtRepository: DebtRepository,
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
            ::HomeData
        ),
        combine(userPreferencesRepository.debtsTabEnabled, userPreferencesRepository.displayName, ::HomeSettings),
        _photoRefreshTrigger
    ) { data, settings, _ ->
        buildState(data.transactions, data.loans, data.chitFunds, data.debts, settings.debtsTabEnabled, settings.displayName)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(greetingPrefix = currentGreetingPrefix())
    )

    fun onScreenEntered() {
        _photoRefreshTrigger.value++
    }

    private fun buildState(
        transactions: List<Transaction>,
        loans: List<Loan>,
        chitFunds: List<ChitFund>,
        debts: List<Debt>,
        debtsTabEnabled: Boolean,
        displayName: String?
    ): HomeUiState {
        // Scoped to the real current calendar month — a deliberate deviation from
        // spec's original "all transactions ever" wording for this card, chosen so the
        // numbers reflect this month's activity rather than being diluted/inflated by
        // backdated setup transactions (e.g. EMI history entered with past dates).
        val currentMonth = ReportPeriod.rangeFor(ReportGranularity.MONTH, Date())
        val currentMonthTransactions = transactions.filter { it.date >= currentMonth.start && it.date < currentMonth.endExclusive }
        val totalIncome = currentMonthTransactions.filter { it.type == CategoryType.INCOME }.sumOf { it.amount }
        val totalExpense = currentMonthTransactions.filter { it.type == CategoryType.EXPENSE }.sumOf { it.amount }

        // Expense-only, matching Calendar's day-wise totals — the real current calendar
        // day, independent of currentMonth above (which is a full-month range).
        val today = Calendar.getInstance()
        val todayExpenseTransactions = transactions.filter {
            it.type == CategoryType.EXPENSE &&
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
        val linkedLoanTransactionsThisMonth = currentMonthTransactions.filter { it.linkedLoanId != null }
        val loanPaidThisMonth = linkedLoanTransactionsThisMonth
            .filter { loanById[it.linkedLoanId]?.type == LoanType.LOAN }
            .sumOf { it.amount }
        val creditCardPaidThisMonth = linkedLoanTransactionsThisMonth
            .filter { loanById[it.linkedLoanId]?.type == LoanType.CREDIT_CARD }
            .sumOf { it.amount }
        val chitFundPaidThisMonth = currentMonthTransactions
            .filter { it.linkedChitFundId != null }
            .sumOf { it.amount }

        return HomeUiState(
            greetingPrefix = currentGreetingPrefix(),
            displayName = displayName,
            initials = initialsFor(displayName),
            photo = profilePhotoStorage.loadPhoto(),
            netBalance = totalIncome - totalExpense,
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
            owedByMeTotal = unsettledDebts.filter { it.direction == DebtDirection.OWED_BY_ME }.sumOf { it.remainingAmount }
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
