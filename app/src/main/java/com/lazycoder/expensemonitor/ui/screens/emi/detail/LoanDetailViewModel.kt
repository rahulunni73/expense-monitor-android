package com.lazycoder.expensemonitor.ui.screens.emi.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.lazycoder.expensemonitor.data.local.entity.Loan
import com.lazycoder.expensemonitor.data.repository.LoanRepository
import com.lazycoder.expensemonitor.domain.InstallmentScheduler
import com.lazycoder.expensemonitor.domain.InstallmentStatus
import com.lazycoder.expensemonitor.domain.MarkInstallmentPaidUseCase
import com.lazycoder.expensemonitor.domain.endDate
import com.lazycoder.expensemonitor.domain.isCompleted
import com.lazycoder.expensemonitor.domain.nextDueInstallment
import com.lazycoder.expensemonitor.domain.remainingBalance
import com.lazycoder.expensemonitor.domain.statusForInstallment
import com.lazycoder.expensemonitor.domain.totalInterest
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

data class InstallmentRow(val number: Int, val dueDate: Date, val status: InstallmentStatus)

data class LoanDetailUiState(val loan: Loan? = null) {
    val name: String get() = loan?.name ?: ""
    val startDate: Date? get() = loan?.startDate
    val installmentAmount: Double get() = loan?.installmentAmount ?: 0.0
    val principalAmount: Double get() = loan?.principalAmount ?: 0.0
    val paidCount: Int get() = loan?.paidInstallments?.size ?: 0
    val numberOfInstallments: Int get() = loan?.numberOfInstallments ?: 0
    val canUndo: Boolean get() = paidCount > 0
    val nextDueInstallment: Int? get() = loan?.nextDueInstallment
    val isCompleted: Boolean get() = loan?.isCompleted ?: false
    val totalPayable: Double get() = loan?.totalPayable ?: 0.0
    val totalInterest: Double get() = loan?.totalInterest ?: 0.0
    val remainingBalance: Double get() = loan?.remainingBalance ?: 0.0
    val endDate: Date? get() = loan?.endDate
    val totalPenalties: Double get() = loan?.totalPenalties ?: 0.0
    val installments: List<InstallmentRow>
        get() = loan?.let { current ->
            (1..current.numberOfInstallments).map { number ->
                InstallmentRow(
                    number = number,
                    dueDate = InstallmentScheduler.dueDate(current.startDate, number),
                    status = current.statusForInstallment(number)
                )
            }
        } ?: emptyList()
}

@HiltViewModel
class LoanDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val loanRepository: LoanRepository,
    private val markInstallmentPaidUseCase: MarkInstallmentPaidUseCase
) : ViewModel() {

    private val loanId: String = savedStateHandle.toRoute<RootDestination.LoanDetail>().loanId

    val uiState: StateFlow<LoanDetailUiState> = loanRepository.observeAll()
        .map { loans -> LoanDetailUiState(loan = loans.firstOrNull { it.id == loanId }) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LoanDetailUiState())

    fun markInstallmentPaid(installmentNumber: Int, paidDate: Date = Date(), penalty: Double = 0.0) {
        val loan = uiState.value.loan ?: return
        viewModelScope.launch {
            markInstallmentPaidUseCase.markLoanInstallmentPaid(
                loan = loan,
                installmentNumber = installmentNumber,
                paidDate = paidDate,
                penalty = penalty,
                loanRepository = loanRepository
            )
        }
    }

    fun undoLastPayment() {
        val loan = uiState.value.loan ?: return
        viewModelScope.launch {
            markInstallmentPaidUseCase.undoLastLoanPayment(loan, loanRepository)
        }
    }

    fun deleteLoan(onDeleted: () -> Unit) {
        val loan = uiState.value.loan ?: return
        viewModelScope.launch {
            loanRepository.delete(loan)
            onDeleted()
        }
    }
}
