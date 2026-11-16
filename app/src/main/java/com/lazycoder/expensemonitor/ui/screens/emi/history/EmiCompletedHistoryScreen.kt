package com.lazycoder.expensemonitor.ui.screens.emi.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import com.lazycoder.expensemonitor.data.local.entity.Loan
import com.lazycoder.expensemonitor.ui.screens.emi.EmiSegment
import com.lazycoder.expensemonitor.domain.cancelledInstallmentCount
import com.lazycoder.expensemonitor.domain.foreclosureTotalPaid
import com.lazycoder.expensemonitor.domain.isForeclosed
import com.lazycoder.expensemonitor.ui.theme.ExpenseRed
import com.lazycoder.expensemonitor.ui.theme.IncomeGreen
import com.lazycoder.expensemonitor.util.CurrencyFormatter
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmiCompletedHistoryScreen(
    onBack: () -> Unit,
    viewModel: EmiCompletedHistoryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Completed") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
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
                if (state.completedLoans.isEmpty()) {
                    EmptyHistoryState("No completed loans yet")
                } else {
                    LazyColumn {
                        items(state.completedLoans, key = { it.id }) { loan ->
                            CompletedLoanRow(loan)
                        }
                    }
                }
            } else {
                if (state.completedChitFunds.isEmpty()) {
                    EmptyHistoryState("No completed chit funds yet")
                } else {
                    LazyColumn {
                        items(state.completedChitFunds, key = { it.id }) { chitFund ->
                            CompletedChitFundRow(chitFund)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyHistoryState(message: String) {
    Box(modifier = Modifier.fillMaxWidth().padding(32.dp)) {
        Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun CompletedLoanRow(loan: Loan) {
    Card(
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
            Column(modifier = Modifier.weight(1f)) {
                Text(loan.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                loan.lender?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                loan.foreclosedDate?.let { foreclosedDate ->
                    Text(
                        "Outstanding ${CurrencyFormatter.format(loan.foreclosureOutstandingAmount ?: 0.0)} + fee ${CurrencyFormatter.format(loan.foreclosureFee ?: 0.0)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "${loan.cancelledInstallmentCount} installments cancelled",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (loan.isForeclosed) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(CurrencyFormatter.format(loan.foreclosureTotalPaid), fontWeight = FontWeight.Bold)
                    Text(
                        "Foreclosed ${loan.foreclosedDate?.let { SimpleDateFormat("d MMM yy", Locale.US).format(it) } ?: ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ExpenseRed
                    )
                }
            } else {
                Text("Paid Off", color = IncomeGreen, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CompletedChitFundRow(chitFund: ChitFund) {
    Card(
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
            Column {
                Text(chitFund.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                chitFund.organizer?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text("Paid Off", color = IncomeGreen, fontWeight = FontWeight.Bold)
        }
    }
}
