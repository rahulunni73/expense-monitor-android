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
import com.lazycoder.expensemonitor.data.repository.CategoryRepository
import com.lazycoder.expensemonitor.data.repository.DebtRepository
import com.lazycoder.expensemonitor.data.repository.TransactionRepository
import com.lazycoder.expensemonitor.navigation.RootDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Date
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DebtDetailUiState(val debt: Debt? = null) {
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
    private val debtRepository: DebtRepository,
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val debtId: String = savedStateHandle.toRoute<RootDestination.DebtDetail>().debtId

    val uiState: StateFlow<DebtDetailUiState> = debtRepository.observeAll()
        .map { debts -> DebtDetailUiState(debt = debts.firstOrNull { it.id == debtId }) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DebtDetailUiState())

    /** Debts are an optional module separate from the Transactions ledger — linking a
     * repayment to a real Transaction stays opt-in per repayment via [recordTransaction],
     * decided by the caller after RecordDebtTransactionDialog. */
    fun logRepayment(amount: Double, recordTransaction: Boolean) {
        val debt = uiState.value.debt ?: return
        val clamped = amount.coerceAtMost(debt.remainingAmount)
        if (clamped <= 0.0) return
        viewModelScope.launch {
            val newAmountRepaid = debt.amountRepaid + clamped
            val settled = newAmountRepaid >= debt.amount
            debtRepository.update(
                debt.copy(
                    amountRepaid = newAmountRepaid,
                    isSettled = settled,
                    settledDate = if (settled) Date() else debt.settledDate
                )
            )
            if (recordTransaction) {
                recordLinkedTransaction(debt, clamped)
            }
        }
    }

    private suspend fun recordLinkedTransaction(debt: Debt, amount: Double) {
        val categoryId = if (debt.direction == DebtDirection.OWED_BY_ME) {
            DEBT_REPAYMENT_CATEGORY_ID
        } else {
            DEBT_COLLECTION_CATEGORY_ID
        }
        val category = categoryRepository.fetchAll().firstOrNull { it.id == categoryId } ?: return
        val title = if (debt.direction == DebtDirection.OWED_BY_ME) {
            "Repayment to ${debt.personName}"
        } else {
            "Repayment from ${debt.personName}"
        }
        transactionRepository.add(
            Transaction(
                id = UUID.randomUUID().toString(),
                title = title,
                amount = amount,
                category = category.name,
                type = category.type,
                date = Date(),
                categoryIcon = category.icon,
                linkedDebtId = debt.id
            )
        )
    }

    private companion object {
        const val DEBT_REPAYMENT_CATEGORY_ID = "cat-debt-repayment"
        const val DEBT_COLLECTION_CATEGORY_ID = "cat-debt-collection"
    }

    fun deleteDebt(onDeleted: () -> Unit) {
        val debt = uiState.value.debt ?: return
        viewModelScope.launch {
            debtRepository.delete(debt)
            onDeleted()
        }
    }
}
