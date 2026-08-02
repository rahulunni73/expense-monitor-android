package com.lazycoder.expensemonitor.ui.screens.emi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import com.lazycoder.expensemonitor.data.local.entity.Loan
import com.lazycoder.expensemonitor.data.repository.ChitFundRepository
import com.lazycoder.expensemonitor.data.repository.LoanRepository
import com.lazycoder.expensemonitor.domain.isCompleted
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

enum class EmiSegment { LOANS, CHIT_FUNDS }

data class EmiUiState(
    val segment: EmiSegment = EmiSegment.LOANS,
    val activeLoans: List<Loan> = emptyList(),
    val activeChitFunds: List<ChitFund> = emptyList()
)

@HiltViewModel
class EmiViewModel @Inject constructor(
    loanRepository: LoanRepository,
    chitFundRepository: ChitFundRepository
) : ViewModel() {

    private val _segment = MutableStateFlow(EmiSegment.LOANS)

    val uiState: StateFlow<EmiUiState> = combine(
        loanRepository.observeAll(),
        chitFundRepository.observeAll(),
        _segment
    ) { loans, chitFunds, segment ->
        EmiUiState(
            segment = segment,
            activeLoans = loans.filterNot { it.isCompleted },
            activeChitFunds = chitFunds.filterNot { it.isCompleted }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = EmiUiState()
    )

    fun onSegmentSelected(segment: EmiSegment) {
        _segment.value = segment
    }
}
