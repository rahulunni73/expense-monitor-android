package com.lazycoder.expensemonitor.ui.screens.emi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import com.lazycoder.expensemonitor.data.local.entity.Loan
import com.lazycoder.expensemonitor.domain.InstallmentScheduler
import com.lazycoder.expensemonitor.domain.InstallmentStatus
import com.lazycoder.expensemonitor.domain.dueDateFor
import com.lazycoder.expensemonitor.domain.nextDueContribution
import com.lazycoder.expensemonitor.domain.nextDueInstallment
import com.lazycoder.expensemonitor.domain.statusForInstallment
import com.lazycoder.expensemonitor.ui.theme.ExpenseRed
import com.lazycoder.expensemonitor.util.CurrencyFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun EmiScreen(
    onAddLoan: () -> Unit,
    onAddChitFund: () -> Unit,
    onOpenLoanDetail: (String) -> Unit,
    onOpenChitFundDetail: (String) -> Unit,
    onOpenHistory: () -> Unit,
    viewModel: EmiViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    // MainTabsScreen's outer Scaffold already reserves the real bottom-bar space, so
    // this Scaffold must not reserve the bottom safeDrawing inset again — but it's
    // still the only Scaffold reserving the top status-bar inset.
    Scaffold(contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top)) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("EMI", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onOpenHistory) {
                        Icon(Icons.Filled.History,tint = MaterialTheme.colorScheme.primary ,contentDescription = "Completed items")
                    }
                    IconButton(
                        onClick = {
                            if (state.segment == EmiSegment.LOANS) onAddLoan() else onAddChitFund()
                        }
                    ) {
                        Icon(Icons.Filled.Add,tint = MaterialTheme.colorScheme.primary ,contentDescription = "Add loan or chit fund")
                    }
                }
            }

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                SegmentedButton(
                    selected = state.segment == EmiSegment.LOANS,
                    onClick = { viewModel.onSegmentSelected(EmiSegment.LOANS) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) { Text("Loans") }
                SegmentedButton(
                    selected = state.segment == EmiSegment.CHIT_FUNDS,
                    onClick = { viewModel.onSegmentSelected(EmiSegment.CHIT_FUNDS) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) { Text("Chit Funds") }
            }

            if (state.segment == EmiSegment.LOANS) {
                if (state.activeLoans.isEmpty()) {
                    EmptyEmiState("No active loans")
                } else {
                    LazyColumn {
                        items(state.activeLoans, key = { it.id }) { loan ->
                            LoanCard(loan = loan, onClick = { onOpenLoanDetail(loan.id) })
                        }
                    }
                }
            } else {
                if (state.activeChitFunds.isEmpty()) {
                    EmptyEmiState("No active chit funds")
                } else {
                    LazyColumn {
                        items(state.activeChitFunds, key = { it.id }) { chitFund ->
                            ChitFundCard(chitFund = chitFund, onClick = { onOpenChitFundDetail(chitFund.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyEmiState(message: String) {
    Box(modifier = Modifier.fillMaxWidth().padding(32.dp)) {
        Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun LoanCard(loan: Loan, onClick: () -> Unit) {
    // Guaranteed non-null: this card only ever renders for the active (non-completed)
    // list, so there's always a next-due installment — no "All Paid" case to handle here.
    val next = loan.nextDueInstallment ?: return
    val status = loan.statusForInstallment(next)
    val dueDate = InstallmentScheduler.dueDate(loan.startDate, next)
    EmiItemRow(
        name = loan.name,
        subtitle = loan.lender,
        amount = loan.installmentAmount,
        status = status,
        dueDate = dueDate,
        onClick = onClick
    )
}

@Composable
private fun ChitFundCard(chitFund: ChitFund, onClick: () -> Unit) {
    val next = chitFund.nextDueContribution ?: return
    val status = chitFund.statusForInstallment(next)
    val dueDate = chitFund.dueDateFor(next)
    EmiItemRow(
        name = chitFund.name,
        subtitle = chitFund.organizer,
        amount = chitFund.monthlyContribution,
        status = status,
        dueDate = dueDate,
        onClick = onClick
    )
}

@Composable
private fun EmiItemRow(
    name: String,
    subtitle: String?,
    amount: Double,
    status: InstallmentStatus,
    dueDate: Date,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.AttachMoney,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    subtitle?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(start = 8.dp)) {
                Text(
                    CurrencyFormatter.format(amount),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val label = (if (status == InstallmentStatus.OVERDUE) "Overdue " else "Due ") + formatDateShort(dueDate)
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (status == InstallmentStatus.OVERDUE) ExpenseRed else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun formatDateShort(date: Date): String = SimpleDateFormat("d MMM", Locale.US).format(date)
