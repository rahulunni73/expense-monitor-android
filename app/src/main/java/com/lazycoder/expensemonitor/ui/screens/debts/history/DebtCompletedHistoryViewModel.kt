package com.lazycoder.expensemonitor.ui.screens.debts.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lazycoder.expensemonitor.data.local.entity.Debt
import com.lazycoder.expensemonitor.data.repository.DebtRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class DebtCompletedHistoryUiState(val settledDebts: List<Debt> = emptyList())

@HiltViewModel
class DebtCompletedHistoryViewModel @Inject constructor(
    debtRepository: DebtRepository
) : ViewModel() {

    val uiState: StateFlow<DebtCompletedHistoryUiState> = debtRepository.observeAll()
        .map { debts ->
            DebtCompletedHistoryUiState(
                settledDebts = debts.filter { it.isSettled }.sortedByDescending { it.settledDate }
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DebtCompletedHistoryUiState())
}
