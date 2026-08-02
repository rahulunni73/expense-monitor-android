package com.lazycoder.expensemonitor.ui.screens.reports.history

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import com.lazycoder.expensemonitor.data.repository.TransactionRepository
import com.lazycoder.expensemonitor.navigation.RootDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class EmiChitHistoryMonthDetailUiState(
    val monthLabel: String = "",
    val transactions: List<Transaction> = emptyList(),
    val total: Double = 0.0
)

@HiltViewModel
class EmiChitHistoryMonthDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    transactionRepository: TransactionRepository
) : ViewModel() {

    private val route = savedStateHandle.toRoute<RootDestination.EmiChitHistoryMonthDetail>()

    val uiState: StateFlow<EmiChitHistoryMonthDetailUiState> = transactionRepository.observeAll()
        .map { transactions ->
            val filtered = transactions
                .filter { transaction ->
                    (transaction.linkedLoanId != null || transaction.linkedChitFundId != null) && isInMonth(transaction)
                }
                .sortedByDescending { it.date }
            EmiChitHistoryMonthDetailUiState(
                monthLabel = monthLabel(),
                transactions = filtered,
                total = filtered.sumOf { it.amount }
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EmiChitHistoryMonthDetailUiState())

    private fun isInMonth(transaction: Transaction): Boolean {
        val calendar = Calendar.getInstance(Locale.US).apply { time = transaction.date }
        return calendar.get(Calendar.YEAR) == route.year && calendar.get(Calendar.MONTH) == route.month
    }

    private fun monthLabel(): String {
        val calendar = Calendar.getInstance(Locale.US).apply { set(route.year, route.month, 1) }
        return SimpleDateFormat("MMMM yyyy", Locale.US).format(calendar.time)
    }
}
