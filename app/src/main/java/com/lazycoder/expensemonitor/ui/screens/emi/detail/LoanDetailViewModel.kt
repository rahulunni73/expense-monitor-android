package com.lazycoder.expensemonitor.ui.screens.emi.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.lazycoder.expensemonitor.data.local.entity.Loan
import com.lazycoder.expensemonitor.data.local.entity.LoanType
import com.lazycoder.expensemonitor.data.repository.LoanRepository
import com.lazycoder.expensemonitor.domain.InstallmentScheduler
import com.lazycoder.expensemonitor.domain.InstallmentStatus
import com.lazycoder.expensemonitor.domain.MarkInstallmentPaidUseCase
import com.lazycoder.expensemonitor.domain.cancelledInstallmentCount
import com.lazycoder.expensemonitor.domain.endDate
import com.lazycoder.expensemonitor.domain.foreclosureTotalPaid
import com.lazycoder.expensemonitor.domain.isForeclosed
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

/** `isCancelled` marks an installment that was never paid because the loan was foreclosed
 * first — it is neither due nor overdue anymore, so the grid styles it separately. */
data class InstallmentRow(
    val number: Int,
    val dueDate: Date,
    val status: InstallmentStatus,
    val isCancelled: Boolean = false
)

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
    val isForeclosed: Boolean get() = loan?.isForeclosed ?: false
    val foreclosedDate: Date? get() = loan?.foreclosedDate
    val foreclosureOutstandingAmount: Double get() = loan?.foreclosureOutstandingAmount ?: 0.0
    val foreclosureFee: Double get() = loan?.foreclosureFee ?: 0.0
    val foreclosureTotalPaid: Double get() = loan?.foreclosureTotalPaid ?: 0.0
    val cancelledInstallmentCount: Int get() = loan?.cancelledInstallmentCount ?: 0
    val remainingInstallmentCount: Int get() = numberOfInstallments - paidCount
    /** Foreclosure applies to loans only (not credit cards), and only while at least one
     * installment is still unpaid. */
    val canForeclose: Boolean
        get() = loan?.type == LoanType.LOAN && nextDueInstallment != null
    val installments: List<InstallmentRow>
        get() = loan?.let { current ->
            (1..current.numberOfInstallments).map { number ->
                val status = current.statusForInstallment(number)
                InstallmentRow(
                    number = number,
                    dueDate = InstallmentScheduler.dueDate(current.startDate, number),
                    status = status,
                    isCancelled = current.isForeclosed && status != InstallmentStatus.PAID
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

    /** Closes the loan early. Deliberately no Transaction is created and there is no way to
     * reopen it — the lump-sum payment is recorded on the loan itself, and every unpaid
     * installment simply stops existing as a due item (matches iOS). */
    fun foreclose(date: Date, outstanding: Double, fee: Double) {
        val loan = uiState.value.loan ?: return
        viewModelScope.launch {
            loanRepository.update(
                loan.copy(
                    foreclosedDate = date,
                    foreclosureOutstandingAmount = outstanding,
                    foreclosureFee = fee
                )
            )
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
