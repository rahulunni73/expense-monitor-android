package com.lazycoder.expensemonitor.ui.screens.reports.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import com.lazycoder.expensemonitor.data.local.entity.Loan
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import com.lazycoder.expensemonitor.data.repository.ChitFundRepository
import com.lazycoder.expensemonitor.data.repository.LoanRepository
import com.lazycoder.expensemonitor.data.repository.TransactionRepository
import com.lazycoder.expensemonitor.domain.InstallmentScheduler
import com.lazycoder.expensemonitor.domain.dueDateFor
import com.lazycoder.expensemonitor.domain.nextDueContribution
import com.lazycoder.expensemonitor.domain.nextDueInstallment
import com.lazycoder.expensemonitor.domain.statusForInstallment
import com.lazycoder.expensemonitor.domain.InstallmentStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class UpcomingItem(
    val name: String,
    val subtitle: String?,
    val amount: Double,
    val dueDate: Date,
    val isOverdue: Boolean
)

data class MonthTotal(val year: Int, val month: Int, val label: String, val total: Double)

data class YearGroup(val year: Int, val months: List<MonthTotal>, val yearTotal: Double)

data class EmiChitHistoryUiState(
    val upcoming: List<UpcomingItem> = emptyList(),
    val yearGroups: List<YearGroup> = emptyList()
)

@HiltViewModel
class EmiChitHistoryViewModel @Inject constructor(
    loanRepository: LoanRepository,
    chitFundRepository: ChitFundRepository,
    transactionRepository: TransactionRepository
) : ViewModel() {

    val uiState: StateFlow<EmiChitHistoryUiState> = combine(
        loanRepository.observeAll(),
        chitFundRepository.observeAll(),
        transactionRepository.observeAll()
    ) { loans, chitFunds, transactions ->
        buildState(loans, chitFunds, transactions)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EmiChitHistoryUiState())

    private fun buildState(loans: List<Loan>, chitFunds: List<ChitFund>, transactions: List<Transaction>): EmiChitHistoryUiState {
        val upcomingLoans = loans.mapNotNull { loan ->
            loan.nextDueInstallment?.let { number ->
                UpcomingItem(
                    name = loan.name,
                    subtitle = loan.lender,
                    amount = loan.installmentAmount,
                    dueDate = InstallmentScheduler.dueDate(loan.startDate, number),
                    isOverdue = loan.statusForInstallment(number) == InstallmentStatus.OVERDUE
                )
            }
        }
        val upcomingChitFunds = chitFunds.mapNotNull { chitFund ->
            chitFund.nextDueContribution?.let { number ->
                UpcomingItem(
                    name = chitFund.name,
                    subtitle = chitFund.organizer,
                    amount = chitFund.monthlyContribution,
                    dueDate = chitFund.dueDateFor(number),
                    isOverdue = chitFund.statusForInstallment(number) == InstallmentStatus.OVERDUE
                )
            }
        }
        val upcoming = (upcomingLoans + upcomingChitFunds).sortedBy { it.dueDate }

        val linkedTransactions = transactions.filter { it.linkedLoanId != null || it.linkedChitFundId != null }
        val monthLabelFormat = SimpleDateFormat("MMMM", Locale.US)
        val monthTotals = linkedTransactions
            .groupBy { transaction ->
                val calendar = Calendar.getInstance(Locale.US).apply { time = transaction.date }
                calendar.get(Calendar.YEAR) to calendar.get(Calendar.MONTH)
            }
            .map { (yearMonth, txns) ->
                val (year, month) = yearMonth
                MonthTotal(
                    year = year,
                    month = month,
                    label = monthLabelFormat.format(txns.first().date),
                    total = txns.sumOf { it.amount }
                )
            }
        val yearGroups = monthTotals
            .groupBy { it.year }
            .map { (year, months) ->
                YearGroup(
                    year = year,
                    months = months.sortedByDescending { it.month },
                    yearTotal = months.sumOf { it.total }
                )
            }
            .sortedByDescending { it.year }

        return EmiChitHistoryUiState(upcoming = upcoming, yearGroups = yearGroups)
    }
}
