package com.lazycoder.expensemonitor.ui.screens.emi.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import com.lazycoder.expensemonitor.data.repository.ChitFundRepository
import com.lazycoder.expensemonitor.domain.InstallmentScheduler
import com.lazycoder.expensemonitor.domain.InstallmentStatus
import com.lazycoder.expensemonitor.domain.MarkInstallmentPaidUseCase
import com.lazycoder.expensemonitor.domain.endDate
import com.lazycoder.expensemonitor.domain.hasReceivedPayout
import com.lazycoder.expensemonitor.domain.isCompleted
import com.lazycoder.expensemonitor.domain.nextDueContribution
import com.lazycoder.expensemonitor.domain.remainingBalance
import com.lazycoder.expensemonitor.domain.statusForInstallment
import com.lazycoder.expensemonitor.domain.totalPayable
import com.lazycoder.expensemonitor.domain.totalPenalties
import com.lazycoder.expensemonitor.navigation.RootDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

data class ChitFundDetailUiState(val chitFund: ChitFund? = null) {
    val name: String get() = chitFund?.name ?: ""
    val startDate: Date? get() = chitFund?.startDate
    val monthlyContribution: Double get() = chitFund?.monthlyContribution ?: 0.0
    val chitValue: Double get() = chitFund?.chitValue ?: 0.0
    val paidCount: Int get() = chitFund?.paidContributions?.size ?: 0
    val numberOfMonths: Int get() = chitFund?.numberOfMonths ?: 0
    val canUndo: Boolean get() = paidCount > 0
    val nextDueContribution: Int? get() = chitFund?.nextDueContribution
    val isCompleted: Boolean get() = chitFund?.isCompleted ?: false
    val hasReceivedPayout: Boolean get() = chitFund?.hasReceivedPayout ?: false
    val totalPayable: Double get() = chitFund?.totalPayable ?: 0.0
    val remainingBalance: Double get() = chitFund?.remainingBalance ?: 0.0
    val endDate: Date? get() = chitFund?.endDate
    val totalPenalties: Double get() = chitFund?.totalPenalties ?: 0.0
    val installments: List<InstallmentRow>
        get() = chitFund?.let { current ->
            (1..current.numberOfMonths).map { number ->
                InstallmentRow(
                    number = number,
                    dueDate = InstallmentScheduler.dueDate(current.startDate, number),
                    status = current.statusForInstallment(number)
                )
            }
        } ?: emptyList()
}

@HiltViewModel
class ChitFundDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val chitFundRepository: ChitFundRepository,
    private val markInstallmentPaidUseCase: MarkInstallmentPaidUseCase
) : ViewModel() {

    private val chitFundId: String = savedStateHandle.toRoute<RootDestination.ChitFundDetail>().chitFundId

    val uiState: StateFlow<ChitFundDetailUiState> = chitFundRepository.observeAll()
        .map { chitFunds -> ChitFundDetailUiState(chitFund = chitFunds.firstOrNull { it.id == chitFundId }) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ChitFundDetailUiState())

    fun markInstallmentPaid(installmentNumber: Int, paidDate: Date = Date(), penalty: Double = 0.0) {
        val chitFund = uiState.value.chitFund ?: return
        viewModelScope.launch {
            markInstallmentPaidUseCase.markChitContributionPaid(
                chitFund = chitFund,
                installmentNumber = installmentNumber,
                paidDate = paidDate,
                penalty = penalty,
                chitFundRepository = chitFundRepository
            )
        }
    }

    fun undoLastPayment() {
        val chitFund = uiState.value.chitFund ?: return
        viewModelScope.launch {
            markInstallmentPaidUseCase.undoLastChitContribution(chitFund, chitFundRepository)
        }
    }

    fun deleteChitFund(onDeleted: () -> Unit) {
        val chitFund = uiState.value.chitFund ?: return
        viewModelScope.launch {
            chitFundRepository.delete(chitFund)
            onDeleted()
        }
    }
}
