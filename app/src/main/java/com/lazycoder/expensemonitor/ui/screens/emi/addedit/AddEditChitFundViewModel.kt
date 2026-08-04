package com.lazycoder.expensemonitor.ui.screens.emi.addedit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import com.lazycoder.expensemonitor.data.repository.ChitFundRepository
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

data class AddEditChitFundUiState(
    val isEditMode: Boolean = false,
    val name: String = "",
    val organizer: String = "",
    val commissionAmount: String = "",
    val monthlyContribution: String = "",
    val chitValue: String = "",
    val numberOfMonths: String = "",
    val startDate: Date = Date(),
    val hasPayout: Boolean = false,
    val payoutMonth: String = "",
    val discountBidAmount: String = ""
) {
    val canSave: Boolean
        get() = name.isNotBlank() &&
            (monthlyContribution.toDoubleOrNull() ?: 0.0) > 0 &&
            (chitValue.toDoubleOrNull() ?: 0.0) > 0 &&
            (numberOfMonths.toIntOrNull() ?: 0) > 0 &&
            (!hasPayout || (payoutMonth.toIntOrNull() ?: 0) > 0)

    /** Chit Value minus the winning auction Discount/Bid Amount minus the fixed
     * Foreman/Agent Commission — the actual amount paid out, computed here rather than
     * manually typed so it can never drift from the numbers behind it. Clamped at 0 in
     * case discount + commission are mistakenly entered larger than the chit value. */
    val computedPayoutAmount: Double
        get() {
            val chit = chitValue.toDoubleOrNull() ?: 0.0
            val discount = discountBidAmount.toDoubleOrNull() ?: 0.0
            val commission = commissionAmount.toDoubleOrNull() ?: 0.0
            return (chit - discount - commission).coerceAtLeast(0.0)
        }
}

@HiltViewModel
class AddEditChitFundViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val chitFundRepository: ChitFundRepository
) : ViewModel() {

    private val chitFundId: String? = savedStateHandle.toRoute<RootDestination.AddEditChitFund>().chitFundId
    private var originalChitFund: ChitFund? = null

    private val _uiState = MutableStateFlow(AddEditChitFundUiState(isEditMode = chitFundId != null))
    val uiState: StateFlow<AddEditChitFundUiState> = _uiState.asStateFlow()

    init {
        chitFundId?.let { id ->
            viewModelScope.launch {
                val existing = chitFundRepository.fetchAll().firstOrNull { it.id == id } ?: return@launch
                originalChitFund = existing
                _uiState.update {
                    it.copy(
                        name = existing.name,
                        organizer = existing.organizer ?: "",
                        commissionAmount = existing.commissionAmount?.let(::formatAmount) ?: "",
                        monthlyContribution = formatAmount(existing.monthlyContribution),
                        chitValue = formatAmount(existing.chitValue),
                        numberOfMonths = existing.numberOfMonths.toString(),
                        startDate = existing.startDate,
                        hasPayout = existing.payoutMonth != null,
                        payoutMonth = existing.payoutMonth?.toString() ?: "",
                        discountBidAmount = existing.discountBidAmount?.let(::formatAmount) ?: ""
                    )
                }
            }
        }
    }

    fun onNameChanged(name: String) {
        _uiState.update { it.copy(name = name) }
    }

    fun onOrganizerChanged(organizer: String) {
        _uiState.update { it.copy(organizer = organizer) }
    }

    fun onCommissionAmountChanged(value: String) {
        _uiState.update { it.copy(commissionAmount = value.filterToAmount()) }
    }

    fun onMonthlyContributionChanged(value: String) {
        _uiState.update { it.copy(monthlyContribution = value.filterToAmount()) }
    }

    fun onChitValueChanged(value: String) {
        _uiState.update { it.copy(chitValue = value.filterToAmount()) }
    }

    fun onNumberOfMonthsChanged(value: String) {
        _uiState.update { it.copy(numberOfMonths = value.filter { char -> char.isDigit() }) }
    }

    fun onStartDateSelected(date: Date) {
        _uiState.update { it.copy(startDate = date) }
    }

    fun onHasPayoutChanged(hasPayout: Boolean) {
        _uiState.update { it.copy(hasPayout = hasPayout) }
    }

    fun onPayoutMonthChanged(value: String) {
        _uiState.update { it.copy(payoutMonth = value.filter { char -> char.isDigit() }) }
    }

    fun onDiscountBidAmountChanged(value: String) {
        _uiState.update { it.copy(discountBidAmount = value.filterToAmount()) }
    }

    fun save(onSaved: () -> Unit) {
        val state = _uiState.value
        if (!state.canSave) return
        viewModelScope.launch {
            val base = originalChitFund ?: ChitFund(
                id = UUID.randomUUID().toString(),
                name = "",
                monthlyContribution = 0.0,
                chitValue = 0.0,
                startDate = Date(),
                numberOfMonths = 0
            )
            val updated = base.copy(
                name = state.name.trim(),
                organizer = state.organizer.trim().ifBlank { null },
                commissionAmount = state.commissionAmount.toDoubleOrNull(),
                monthlyContribution = state.monthlyContribution.toDoubleOrNull() ?: 0.0,
                chitValue = state.chitValue.toDoubleOrNull() ?: 0.0,
                numberOfMonths = state.numberOfMonths.toIntOrNull() ?: 0,
                startDate = state.startDate,
                payoutMonth = if (state.hasPayout) state.payoutMonth.toIntOrNull() else null,
                discountBidAmount = if (state.hasPayout) state.discountBidAmount.toDoubleOrNull() else null,
                payoutAmount = if (state.hasPayout) state.computedPayoutAmount else null
            )
            if (originalChitFund != null) chitFundRepository.update(updated) else chitFundRepository.add(updated)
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
