package com.lazycoder.expensemonitor.ui.screens.emi.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import com.lazycoder.expensemonitor.data.local.entity.Loan
import com.lazycoder.expensemonitor.data.repository.ChitFundRepository
import com.lazycoder.expensemonitor.data.repository.LoanRepository
import com.lazycoder.expensemonitor.domain.isCompleted
import com.lazycoder.expensemonitor.ui.screens.emi.EmiSegment
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class EmiCompletedHistoryUiState(
    val segment: EmiSegment = EmiSegment.LOANS,
    val completedLoans: List<Loan> = emptyList(),
    val completedChitFunds: List<ChitFund> = emptyList()
)

@HiltViewModel
class EmiCompletedHistoryViewModel @Inject constructor(
    loanRepository: LoanRepository,
    chitFundRepository: ChitFundRepository
) : ViewModel() {

    private val _segment = MutableStateFlow(EmiSegment.LOANS)

    val uiState: StateFlow<EmiCompletedHistoryUiState> = combine(
        loanRepository.observeAll(),
        chitFundRepository.observeAll(),
        _segment
    ) { loans, chitFunds, segment ->
        EmiCompletedHistoryUiState(
            segment = segment,
            completedLoans = loans.filter { it.isCompleted },
            completedChitFunds = chitFunds.filter { it.isCompleted }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = EmiCompletedHistoryUiState()
    )

    fun onSegmentSelected(segment: EmiSegment) {
        _segment.value = segment
    }
}
