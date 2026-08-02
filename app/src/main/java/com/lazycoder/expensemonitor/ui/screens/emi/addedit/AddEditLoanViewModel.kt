package com.lazycoder.expensemonitor.ui.screens.emi.addedit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.lazycoder.expensemonitor.data.local.entity.Loan
import com.lazycoder.expensemonitor.data.local.entity.LoanType
import com.lazycoder.expensemonitor.data.repository.LoanRepository
import com.lazycoder.expensemonitor.navigation.RootDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Date
import java.util.UUID
import javax.inject.Inject

data class AddEditLoanUiState(
    val isEditMode: Boolean = false,
    val type: LoanType = LoanType.LOAN,
    val name: String = "",
    val lender: String = "",
    val principalAmount: String = "",
    val installmentAmount: String = "",
    val numberOfInstallments: String = "",
    val startDate: Date = Date()
) {
    val canSave: Boolean
        get() = name.isNotBlank() &&
            (installmentAmount.toDoubleOrNull() ?: 0.0) > 0 &&
            (numberOfInstallments.toIntOrNull() ?: 0) > 0
}

@HiltViewModel
class AddEditLoanViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val loanRepository: LoanRepository
) : ViewModel() {

    private val loanId: String? = savedStateHandle.toRoute<RootDestination.AddEditLoan>().loanId
    private var originalLoan: Loan? = null

    private val _uiState = MutableStateFlow(AddEditLoanUiState(isEditMode = loanId != null))
    val uiState: StateFlow<AddEditLoanUiState> = _uiState.asStateFlow()

    init {
        loanId?.let { id ->
            viewModelScope.launch {
                val existing = loanRepository.fetchAll().firstOrNull { it.id == id } ?: return@launch
                originalLoan = existing
                _uiState.update {
                    it.copy(
                        type = existing.type,
                        name = existing.name,
                        lender = existing.lender ?: "",
                        principalAmount = if (existing.principalAmount > 0) formatAmount(existing.principalAmount) else "",
                        installmentAmount = formatAmount(existing.installmentAmount),
                        numberOfInstallments = existing.numberOfInstallments.toString(),
                        startDate = existing.startDate
                    )
                }
            }
        }
    }

    fun onTypeSelected(type: LoanType) {
        _uiState.update { it.copy(type = type) }
    }

    fun onNameChanged(name: String) {
        _uiState.update { it.copy(name = name) }
    }

    fun onLenderChanged(lender: String) {
        _uiState.update { it.copy(lender = lender) }
    }

    fun onPrincipalAmountChanged(value: String) {
        _uiState.update { it.copy(principalAmount = value.filterToAmount()) }
    }

    fun onInstallmentAmountChanged(value: String) {
        _uiState.update { it.copy(installmentAmount = value.filterToAmount()) }
    }

    fun onNumberOfInstallmentsChanged(value: String) {
        _uiState.update { it.copy(numberOfInstallments = value.filter { char -> char.isDigit() }) }
    }

    fun onStartDateSelected(date: Date) {
        _uiState.update { it.copy(startDate = date) }
    }

    fun save(onSaved: () -> Unit) {
        val state = _uiState.value
        if (!state.canSave) return
        viewModelScope.launch {
            val base = originalLoan ?: Loan(
                id = UUID.randomUUID().toString(),
                name = "",
                type = LoanType.LOAN,
                installmentAmount = 0.0,
                startDate = Date(),
                numberOfInstallments = 0
            )
            val updated = base.copy(
                name = state.name.trim(),
                type = state.type,
                installmentAmount = state.installmentAmount.toDoubleOrNull() ?: 0.0,
                startDate = state.startDate,
                numberOfInstallments = state.numberOfInstallments.toIntOrNull() ?: 0,
                lender = state.lender.trim().ifBlank { null },
                principalAmount = state.principalAmount.toDoubleOrNull() ?: 0.0
            )
            if (originalLoan != null) loanRepository.update(updated) else loanRepository.add(updated)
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
