package com.lazycoder.expensemonitor.ui.screens.debts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lazycoder.expensemonitor.data.local.entity.Debt
import com.lazycoder.expensemonitor.data.local.entity.DebtDirection
import com.lazycoder.expensemonitor.data.repository.DebtRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DebtsUiState(
    val segment: DebtDirection = DebtDirection.OWED_TO_ME,
    val debtsOwedToMe: List<Debt> = emptyList(),
    val debtsOwedByMe: List<Debt> = emptyList()
)

@HiltViewModel
class DebtsViewModel @Inject constructor(
    debtRepository: DebtRepository
) : ViewModel() {

    private val _segment = MutableStateFlow(DebtDirection.OWED_TO_ME)

    val uiState: StateFlow<DebtsUiState> = combine(
        debtRepository.observeAll(),
        _segment
    ) { debts, segment ->
        val unsettled = debts.filterNot { it.isSettled }.sortedByDescending { it.date }
        DebtsUiState(
            segment = segment,
            debtsOwedToMe = unsettled.filter { it.direction == DebtDirection.OWED_TO_ME },
            debtsOwedByMe = unsettled.filter { it.direction == DebtDirection.OWED_BY_ME }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DebtsUiState()
    )

    fun onSegmentSelected(segment: DebtDirection) {
        _segment.value = segment
    }
}
