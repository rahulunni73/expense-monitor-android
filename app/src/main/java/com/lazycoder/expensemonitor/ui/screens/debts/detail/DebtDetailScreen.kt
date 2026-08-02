package com.lazycoder.expensemonitor.ui.screens.debts.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material3.Scaffold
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
import com.lazycoder.expensemonitor.ui.components.CancelHeader
import com.lazycoder.expensemonitor.ui.components.LogRepaymentDialog
import com.lazycoder.expensemonitor.ui.components.RecordDebtTransactionDialog
import com.lazycoder.expensemonitor.ui.theme.ExpenseRed
import com.lazycoder.expensemonitor.ui.theme.IncomeGreen
import com.lazycoder.expensemonitor.util.CurrencyFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DebtDetailScreen(
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    viewModel: DebtDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var showRepaymentDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var pendingRepaymentAmount by remember { mutableStateOf<Double?>(null) }
    val debt = state.debt

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            CancelHeader(
                title = state.personName,
                onCancel = onBack,
                actions = {
                    if (debt != null) {
                        IconButton(onClick = { onEdit(debt.id) }) {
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
                SummaryCard(state)
                DetailsCard(state)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                if (state.isSettled) {
                    Text(
                        "Settled",
                        color = IncomeGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.titleMedium
                    )
                } else {
                    Button(
                        onClick = { showRepaymentDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Log Repayment") }
                }
            }
        }
    }

    if (showRepaymentDialog) {
        LogRepaymentDialog(
            remainingAmount = state.remainingAmount,
            onDismiss = { showRepaymentDialog = false },
            onConfirm = { amount ->
                showRepaymentDialog = false
                pendingRepaymentAmount = amount
            }
        )
    }

    pendingRepaymentAmount?.let { amount ->
        RecordDebtTransactionDialog(
            amount = amount,
            direction = state.direction,
            onDismiss = { pendingRepaymentAmount = null },
            onResult = { recordTransaction ->
                viewModel.logRepayment(amount, recordTransaction)
                pendingRepaymentAmount = null
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete this debt?") },
            text = { Text("This can't be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    viewModel.deleteDebt(onBack)
                }) { Text("Delete", color = ExpenseRed) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SummaryCard(state: DebtDetailUiState) {
    Card(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Amount", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    CurrencyFormatter.format(state.amount),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Remaining",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 12.dp)
                )
                Text(
                    CurrencyFormatter.format(state.remainingAmount),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(modifier = Modifier.size(80.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { state.progress.toFloat() },
                    modifier = Modifier.fillMaxSize(),
                    strokeWidth = 8.dp,
                    trackColor = MaterialTheme.colorScheme.outlineVariant
                )
                Text(
                    "${(state.progress * 100).toInt()}%",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun DetailsCard(state: DebtDetailUiState) {
    Card(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            DetailRow("Direction", state.direction.title)
            state.date?.let { DetailRow("Date", formatDate(it)) }
            DetailRow("Repaid", CurrencyFormatter.format(state.amountRepaid))
            state.note?.let { DetailRow("Note", it) }
            state.settledDate?.let { DetailRow("Settled On", formatDate(it), valueColor = IncomeGreen) }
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

private fun formatDate(date: Date): String = SimpleDateFormat("d MMM yyyy", Locale.US).format(date)
