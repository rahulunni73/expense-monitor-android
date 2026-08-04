package com.lazycoder.expensemonitor.ui.screens.emi.addedit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lazycoder.expensemonitor.ui.components.CancelHeader
import com.lazycoder.expensemonitor.ui.components.LabeledInputField
import com.lazycoder.expensemonitor.util.CurrencyFormatter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditChitFundScreen(
    onDone: () -> Unit,
    onBack: () -> Unit,
    viewModel: AddEditChitFundViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var showDatePicker by remember { mutableStateOf(false) }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            CancelHeader(title = if (state.isEditMode) "Edit Chit Fund" else "Add Chit Fund", onCancel = onBack)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LabeledInputField(
                    label = "Name",
                    value = state.name,
                    onValueChange = viewModel::onNameChanged,
                    placeholder = "e.g. Office Chit"
                )
                LabeledInputField(
                    label = "Organizer (optional)",
                    value = state.organizer,
                    onValueChange = viewModel::onOrganizerChanged,
                    placeholder = "e.g. Shriram Chits"
                )
                LabeledInputField(
                    label = "Agent/Organizer Commission (optional)",
                    value = state.commissionAmount,
                    onValueChange = viewModel::onCommissionAmountChanged,
                    placeholder = "0",
                    leadingText = "₹",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                LabeledInputField(
                    label = "Monthly Contribution",
                    value = state.monthlyContribution,
                    onValueChange = viewModel::onMonthlyContributionChanged,
                    placeholder = "0",
                    leadingText = "₹",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                LabeledInputField(
                    label = "Chit Value",
                    value = state.chitValue,
                    onValueChange = viewModel::onChitValueChanged,
                    placeholder = "0",
                    leadingText = "₹",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                LabeledInputField(
                    label = "Number of Months",
                    value = state.numberOfMonths,
                    onValueChange = viewModel::onNumberOfMonthsChanged,
                    placeholder = "e.g. 20",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                        .clickable { showDatePicker = true }
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("First Contribution Due Date", color = MaterialTheme.colorScheme.primary)
                    Text(formatDate(state.startDate), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(
                    text = "Every contribution repeats on day ${dayOfMonth(state.startDate)} of each " +
                        "month after this one.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Payout received?")
                    Switch(checked = state.hasPayout, onCheckedChange = viewModel::onHasPayoutChanged)
                }

                AnimatedVisibility(visible = state.hasPayout) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        LabeledInputField(
                            label = "Payout Month",
                            value = state.payoutMonth,
                            onValueChange = viewModel::onPayoutMonthChanged,
                            placeholder = "e.g. 6",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        LabeledInputField(
                            label = "Discount/Bid Amount",
                            value = state.discountBidAmount,
                            onValueChange = viewModel::onDiscountBidAmountChanged,
                            placeholder = "0",
                            leadingText = "₹",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        // Read-only — Chit Value minus Discount/Bid Amount minus
                        // Commission, computed live so it can never drift from the
                        // numbers actually entered above.
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Prize Money (Net Payout)", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                CurrencyFormatter.format(state.computedPayoutAmount),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Button(
                    onClick = { viewModel.save(onDone) },
                    enabled = state.canSave,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Save") }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = state.startDate.time)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { viewModel.onStartDateSelected(Date(it)) }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

private fun formatDate(date: Date): String = SimpleDateFormat("d MMM yyyy", Locale.US).format(date)

private fun dayOfMonth(date: Date): Int = Calendar.getInstance().apply { time = date }.get(Calendar.DAY_OF_MONTH)
