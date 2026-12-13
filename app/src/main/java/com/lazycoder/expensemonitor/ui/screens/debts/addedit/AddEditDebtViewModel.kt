package com.lazycoder.expensemonitor.ui.screens.debts.addedit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.lazycoder.expensemonitor.data.local.entity.Debt
import com.lazycoder.expensemonitor.data.local.entity.DebtDirection
import com.lazycoder.expensemonitor.data.repository.DebtRepository
import com.lazycoder.expensemonitor.data.repository.TransactionRepository
import com.lazycoder.expensemonitor.domain.DebtEntryKind
import com.lazycoder.expensemonitor.domain.DebtLedger
import com.lazycoder.expensemonitor.domain.debtEntryKind
import com.lazycoder.expensemonitor.navigation.RootDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Date
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddEditDebtUiState(
    val isEditMode: Boolean = false,
    val direction: DebtDirection = DebtDirection.OWED_TO_ME,
    val personName: String = "",
    val amount: String = "",
    val note: String = "",
    val date: Date = Date(),
    val amountRepaid: Double = 0.0,
    // Which way the money went cannot change once repayments or interest are recorded.
    val directionLocked: Boolean = false,
    val hasOpeningEntry: Boolean = false
) {
    val belowRepaid: Boolean
        get() = amount.toDoubleOrNull()?.let { it < amountRepaid - 0.005 } ?: false
    val canSave: Boolean
        get() = personName.isNotBlank() && (amount.toDoubleOrNull() ?: 0.0) > 0 && !belowRepaid
}

@HiltViewModel
class AddEditDebtViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val debtRepository: DebtRepository,
    private val transactionRepository: TransactionRepository,
    private val debtLedger: DebtLedger
) : ViewModel() {

    private val debtId: String? = savedStateHandle.toRoute<RootDestination.AddEditDebt>().debtId
    private var originalDebt: Debt? = null

    private val _uiState = MutableStateFlow(AddEditDebtUiState(isEditMode = debtId != null))
    val uiState: StateFlow<AddEditDebtUiState> = _uiState.asStateFlow()

    init {
        debtId?.let { id ->
            viewModelScope.launch {
                val existing = debtRepository.fetchAll().firstOrNull { it.id == id } ?: return@launch
                originalDebt = existing
                val kinds = transactionRepository.fetchAll()
                    .filter { entry -> entry.linkedDebtId == id }
                    .map { entry -> entry.debtEntryKind }
                _uiState.update {
                    it.copy(
                        direction = existing.direction,
                        personName = existing.personName,
                        amount = formatAmount(existing.amount),
                        note = existing.note ?: "",
                        date = existing.date,
                        amountRepaid = existing.amountRepaid,
                        directionLocked = existing.amountRepaid > 0 || kinds.any { kind -> kind != DebtEntryKind.OPENING },
                        hasOpeningEntry = DebtEntryKind.OPENING in kinds
                    )
                }
            }
        }
    }

    fun onDirectionSelected(direction: DebtDirection) {
        _uiState.update { it.copy(direction = direction) }
    }

    fun onPersonNameChanged(value: String) {
        _uiState.update { it.copy(personName = value) }
    }

    fun onAmountChanged(value: String) {
        _uiState.update { it.copy(amount = value.filterToAmount()) }
    }

    fun onNoteChanged(value: String) {
        _uiState.update { it.copy(note = value) }
    }

    fun onDateSelected(date: Date) {
        _uiState.update { it.copy(date = date) }
    }

    fun save(onSaved: () -> Unit) {
        val state = _uiState.value
        if (!state.canSave) return
        viewModelScope.launch {
            val base = originalDebt ?: Debt(
                id = UUID.randomUUID().toString(),
                personName = "",
                direction = DebtDirection.OWED_TO_ME,
                amount = 0.0,
                date = Date()
            )
            val updated = base.copy(
                personName = state.personName.trim(),
                direction = state.direction,
                amount = state.amount.toDoubleOrNull() ?: 0.0,
                date = state.date,
                note = state.note.trim().ifBlank { null }
            )
            if (originalDebt != null) debtLedger.edit(updated) else debtLedger.create(updated)
            onSaved()
        }
    }
}

private fun String.filterToAmount(): String {
    val result = StringBuilder()
    var seenDot = false
    for (char in this) {
        when {
            char.isDigit() -> result.append(char)
            char == '.' && !seenDot -> {
                result.append(char)
                seenDot = true
            }
        }
    }
    return result.toString()
}

private fun formatAmount(amount: Double): String =
    if (amount == amount.toLong().toDouble()) amount.toLong().toString() else amount.toString()
