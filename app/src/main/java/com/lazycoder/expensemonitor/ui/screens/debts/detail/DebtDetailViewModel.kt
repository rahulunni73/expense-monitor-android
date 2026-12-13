package com.lazycoder.expensemonitor.ui.screens.debts.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.lazycoder.expensemonitor.data.local.entity.Debt
import com.lazycoder.expensemonitor.data.local.entity.DebtDirection
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import com.lazycoder.expensemonitor.data.local.entity.progress
import com.lazycoder.expensemonitor.data.local.entity.remainingAmount
import com.lazycoder.expensemonitor.data.repository.DebtRepository
import com.lazycoder.expensemonitor.data.repository.TransactionRepository
import com.lazycoder.expensemonitor.domain.DebtLedger
import com.lazycoder.expensemonitor.navigation.RootDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Date
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DebtDetailUiState(
    val debt: Debt? = null,
    // This debt's entries in Transactions, newest first.
    val entries: List<Transaction> = emptyList()
) {
    val personName: String get() = debt?.personName ?: ""
    val direction: DebtDirection get() = debt?.direction ?: DebtDirection.OWED_TO_ME
    val amount: Double get() = debt?.amount ?: 0.0
    val amountRepaid: Double get() = debt?.amountRepaid ?: 0.0
    val remainingAmount: Double get() = debt?.remainingAmount ?: 0.0
    val progress: Double get() = debt?.progress ?: 0.0
    val date: Date? get() = debt?.date
    val note: String? get() = debt?.note
    val isSettled: Boolean get() = debt?.isSettled ?: false
    val settledDate: Date? get() = debt?.settledDate
}

@HiltViewModel
class DebtDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    debtRepository: DebtRepository,
    transactionRepository: TransactionRepository,
    private val debtLedger: DebtLedger
) : ViewModel() {

    private val debtId: String = savedStateHandle.toRoute<RootDestination.DebtDetail>().debtId

    val uiState: StateFlow<DebtDetailUiState> = combine(
        debtRepository.observeAll(),
        transactionRepository.observeAll()
    ) { debts, transactions ->
        DebtDetailUiState(
            debt = debts.firstOrNull { it.id == debtId },
            entries = transactions.filter { it.linkedDebtId == debtId }.sortedByDescending { it.date }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DebtDetailUiState())

    fun logRepayment(amount: Double, interest: Double, date: Date) {
        viewModelScope.launch { debtLedger.logRepayment(debtId, amount, interest, date) }
    }

    fun deleteEntry(entry: Transaction) {
        viewModelScope.launch { debtLedger.deleteEntry(entry) }
    }

    fun deleteDebt(onDeleted: () -> Unit) {
        val debt = uiState.value.debt ?: return
        viewModelScope.launch {
            debtLedger.delete(debt)
            onDeleted()
        }
    }
}
