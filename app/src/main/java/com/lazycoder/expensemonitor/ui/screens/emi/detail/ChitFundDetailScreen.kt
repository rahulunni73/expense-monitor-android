package com.lazycoder.expensemonitor.ui.screens.emi.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lazycoder.expensemonitor.domain.InstallmentStatus
import com.lazycoder.expensemonitor.ui.components.CancelHeader
import com.lazycoder.expensemonitor.ui.components.OverdueConfirmationDialog
import com.lazycoder.expensemonitor.ui.theme.ExpenseRed
import com.lazycoder.expensemonitor.ui.theme.IncomeGreen
import com.lazycoder.expensemonitor.util.CurrencyFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChitFundDetailScreen(
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    viewModel: ChitFundDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var showOverdueDialogFor by remember { mutableStateOf<Int?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val chitFund = state.chitFund

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            CancelHeader(
                title = state.name,
                onCancel = onBack,
                actions = {
                    if (chitFund != null) {
                        IconButton(onClick = { onEdit(chitFund.id) }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit")
                        }
                        IconButton(onClick = { showDeleteConfirm = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = ExpenseRed)
                        }
                    }
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                MonthlyRemainingSummary(state)
                DetailsCard(state)

                Text(
                    "Payment History",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 20.dp, bottom = 12.dp)
                )
                InstallmentGrid(
                    installments = state.installments,
                    onBadgeClick = { row ->
                        if (row.number != state.nextDueContribution) return@InstallmentGrid
                        if (row.status == InstallmentStatus.OVERDUE) {
                            showOverdueDialogFor = row.number
                        } else {
                            viewModel.markInstallmentPaid(row.number)
                        }
                    }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = viewModel::undoLastPayment,
                    enabled = state.canUndo,
                    modifier = Modifier.weight(1f)
                ) { Text("Undo last payment") }
                Button(
                    onClick = {
                        val next = state.nextDueContribution ?: return@Button
                        val status = state.installments.firstOrNull { it.number == next }?.status
                        if (status == InstallmentStatus.OVERDUE) {
                            showOverdueDialogFor = next
                        } else {
                            viewModel.markInstallmentPaid(next)
                        }
                    },
                    enabled = state.nextDueContribution != null,
                    modifier = Modifier.weight(1f)
                ) { Text("Mark Paid") }
            }
        }
    }

    showOverdueDialogFor?.let { installmentNumber ->
        val dueDate = state.installments.firstOrNull { it.number == installmentNumber }?.dueDate ?: Date()
        OverdueConfirmationDialog(
            dueDate = dueDate,
            onDismiss = { showOverdueDialogFor = null },
            onConfirm = { paidDate, penalty ->
                viewModel.markInstallmentPaid(installmentNumber, paidDate, penalty)
                showOverdueDialogFor = null
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete this chit fund?") },
            text = { Text("This can't be undone. Transactions already recorded for it are kept.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    viewModel.deleteChitFund(onBack)
                }) { Text("Delete", color = ExpenseRed) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun MonthlyRemainingSummary(state: ChitFundDetailUiState) {
    Card(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Monthly", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    CurrencyFormatter.format(state.monthlyContribution),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Remaining",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 12.dp)
                )
                Text(
                    CurrencyFormatter.format(state.remainingBalance),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(modifier = Modifier.size(80.dp), contentAlignment = Alignment.Center) {
                val fraction = if (state.numberOfMonths > 0) {
                    state.paidCount.toFloat() / state.numberOfMonths
                } else {
                    0f
                }
                CircularProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier.fillMaxSize(),
                    strokeWidth = 8.dp,
                    trackColor = MaterialTheme.colorScheme.outlineVariant
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${state.paidCount}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        "of ${state.numberOfMonths}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailsCard(state: ChitFundDetailUiState) {
    Card(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val start = state.startDate
            val end = state.endDate
            if (start != null && end != null) {
                DetailRow("Duration", "${formatDate(start)} – ${formatDate(end)}")
            }
            DetailRow("Chit Value", CurrencyFormatter.format(state.chitValue))
            DetailRow("Total Payable", CurrencyFormatter.format(state.totalPayable))
            DetailRow("Payout Received", if (state.hasReceivedPayout) "Yes" else "No")
            // Falls back gracefully for chit funds saved before this breakdown existed —
            // discountBidAmount/commissionAmount are null there, so only the plain
            // Payout Amount they already had shows, nothing new appears unset.
            if (state.hasReceivedPayout) {
                state.chitFund?.payoutMonth?.let { DetailRow("Payout Month", "Month $it") }
                state.chitFund?.discountBidAmount?.let {
                    DetailRow("Discount/Bid Amount", CurrencyFormatter.format(it))
                }
                state.chitFund?.commissionAmount?.let {
                    DetailRow("Agent/Organizer Commission", CurrencyFormatter.format(it))
                }
                state.chitFund?.payoutAmount?.let {
                    DetailRow("Prize Money (Net Payout)", CurrencyFormatter.format(it), valueColor = IncomeGreen)
                }
            }
            if (state.totalPenalties > 0) {
                DetailRow("Total Penalties", CurrencyFormatter.format(state.totalPenalties), valueColor = ExpenseRed)
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String, valueColor: Color = Color.Unspecified) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Bold, color = valueColor)
    }
}

@Composable
private fun InstallmentGrid(installments: List<InstallmentRow>, onBadgeClick: (InstallmentRow) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        installments.chunked(4).forEach { rowItems ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowItems.forEach { row ->
                    InstallmentBadge(row = row, onClick = { onBadgeClick(row) }, modifier = Modifier.weight(1f))
                }
                repeat(4 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun InstallmentBadge(row: InstallmentRow, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (row.status == InstallmentStatus.PAID) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        onClick = onClick,
        modifier = modifier.aspectRatio(1.3f)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            val contentColor = if (row.status == InstallmentStatus.PAID) {
                MaterialTheme.colorScheme.onPrimary
            } else if (row.status == InstallmentStatus.OVERDUE) {
                ExpenseRed
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
            Text("${row.number}", fontWeight = FontWeight.Bold, color = contentColor)
            Text(formatDateShort(row.dueDate), style = MaterialTheme.typography.labelSmall, color = contentColor)
        }
    }
}

private fun formatDate(date: Date): String = SimpleDateFormat("MMM yyyy", Locale.US).format(date)

private fun formatDateShort(date: Date): String = SimpleDateFormat("d MMM yy", Locale.US).format(date)
