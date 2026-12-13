package com.lazycoder.expensemonitor.ui.screens.home

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lazycoder.expensemonitor.data.local.entity.Category
import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import com.lazycoder.expensemonitor.data.local.entity.Loan
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import com.lazycoder.expensemonitor.data.preferences.UserPreferencesRepository
import com.lazycoder.expensemonitor.data.repository.CategoryRepository
import com.lazycoder.expensemonitor.data.repository.ChitFundRepository
import com.lazycoder.expensemonitor.data.repository.LoanRepository
import com.lazycoder.expensemonitor.data.repository.TransactionRepository
import com.lazycoder.expensemonitor.domain.DashboardWidget
import com.lazycoder.expensemonitor.domain.NextPayment
import com.lazycoder.expensemonitor.domain.PeriodSummary
import com.lazycoder.expensemonitor.domain.ReportGranularity
import com.lazycoder.expensemonitor.domain.ReportPeriod
import com.lazycoder.expensemonitor.domain.SpendingBar
import com.lazycoder.expensemonitor.domain.SpendingPace
import com.lazycoder.expensemonitor.domain.everydaySpendingByDay
import com.lazycoder.expensemonitor.domain.everydaySpendingByMonth
import com.lazycoder.expensemonitor.domain.nextPayment
import com.lazycoder.expensemonitor.domain.periodSummary
import com.lazycoder.expensemonitor.domain.spendingPace
import com.lazycoder.expensemonitor.profile.ProfilePhotoStorage
import com.lazycoder.expensemonitor.ui.screens.reports.BreakdownSlice
import com.lazycoder.expensemonitor.ui.screens.reports.breakdownSlices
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
import kotlinx.coroutines.launch

data class HomeUiState(
    val greetingPrefix: String = "Good morning",
    val displayName: String? = null,
    val initials: String? = null,
    val photo: Bitmap? = null,
    val summary: PeriodSummary = PeriodSummary(),
    val widget: DashboardWidget = DashboardWidget.SPENDING_PACE,
    val pace: SpendingPace = SpendingPace(),
    val dayBars: List<SpendingBar> = emptyList(),
    val monthBars: List<SpendingBar> = emptyList(),
    val breakdown: List<BreakdownSlice> = emptyList(),
    val nextPayment: NextPayment? = null,
    val nextPaymentDaysAway: Int = 0,
    val amountsHidden: Boolean = false,
    // Keeps the screen from flashing ₹0 before the entries are read.
    val isLoaded: Boolean = false
) {
    val greetingName: String get() = displayName ?: "Welcome"
}

private data class HomeData(
    val transactions: List<Transaction>,
    val loans: List<Loan>,
    val chitFunds: List<ChitFund>,
    val categories: List<Category>
)

private data class HomeSettings(val displayName: String?, val amountsHidden: Boolean, val widget: DashboardWidget)

@HiltViewModel
class HomeViewModel @Inject constructor(
    transactionRepository: TransactionRepository,
    loanRepository: LoanRepository,
    chitFundRepository: ChitFundRepository,
    categoryRepository: CategoryRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val profilePhotoStorage: ProfilePhotoStorage
) : ViewModel() {

    // Bumped whenever Home re-enters composition (see onScreenEntered) — the photo lives
    // in a plain file, not a Flow, so this forces a fresh disk read, matching spec's
    // "refreshed whenever returning from Profile to Home" rule.
    private val _refreshTrigger = MutableStateFlow(0)

    val uiState: StateFlow<HomeUiState> = combine(
        combine(
            transactionRepository.observeAll(),
            loanRepository.observeAll(),
            chitFundRepository.observeAll(),
            categoryRepository.observeAll(),
            ::HomeData
        ),
        combine(
            userPreferencesRepository.displayName,
            userPreferencesRepository.homeAmountsHidden,
            userPreferencesRepository.dashboardWidget,
            ::HomeSettings
        ),
        _refreshTrigger
    ) { data, settings, _ -> buildState(data, settings) }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(greetingPrefix = currentGreetingPrefix())
    )

    fun onScreenEntered() {
        _refreshTrigger.value++
    }

    fun onAmountsHiddenToggled() {
        val hidden = !uiState.value.amountsHidden
        viewModelScope.launch { userPreferencesRepository.setHomeAmountsHidden(hidden) }
    }

    private suspend fun buildState(data: HomeData, settings: HomeSettings): HomeUiState {
        val today = Date()
        // Only the real current month, so backdated setup entries (e.g. old EMIs) don't
        // change what is left now.
        val month = ReportPeriod.rangeFor(ReportGranularity.MONTH, today)
        val monthTransactions = data.transactions.filter { it.date >= month.start && it.date < month.endExclusive }
        val payment = nextPayment(data.loans, data.chitFunds)

        return HomeUiState(
            greetingPrefix = currentGreetingPrefix(),
            displayName = settings.displayName,
            initials = initialsFor(settings.displayName),
            photo = profilePhotoStorage.loadPhoto(),
            summary = monthTransactions.periodSummary(),
            widget = settings.widget,
            pace = data.transactions.spendingPace(today),
            dayBars = data.transactions.everydaySpendingByDay(today),
            monthBars = data.transactions.everydaySpendingByMonth(today),
            breakdown = monthTransactions.breakdownSlices(data.categories),
            nextPayment = payment,
            nextPaymentDaysAway = payment?.daysAway(today) ?: 0,
            amountsHidden = settings.amountsHidden,
            isLoaded = true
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
