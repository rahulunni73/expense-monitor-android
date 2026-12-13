package com.lazycoder.expensemonitor.ui.screens.debts.addedit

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
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lazycoder.expensemonitor.data.local.entity.DebtDirection
import com.lazycoder.expensemonitor.ui.components.CancelHeader
import com.lazycoder.expensemonitor.ui.components.LabeledInputField
import com.lazycoder.expensemonitor.util.CurrencyFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditDebtScreen(
    onDone: () -> Unit,
    onBack: () -> Unit,
    viewModel: AddEditDebtViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var showDatePicker by remember { mutableStateOf(false) }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            CancelHeader(title = if (state.isEditMode) "Edit Debt" else "Add Debt", onCancel = onBack)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = state.direction == DebtDirection.OWED_TO_ME,
                        enabled = !state.directionLocked,
                        onClick = { viewModel.onDirectionSelected(DebtDirection.OWED_TO_ME) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) { Text(DebtDirection.OWED_TO_ME.title) }
                    SegmentedButton(
                        selected = state.direction == DebtDirection.OWED_BY_ME,
                        enabled = !state.directionLocked,
                        onClick = { viewModel.onDirectionSelected(DebtDirection.OWED_BY_ME) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                    ) { Text(DebtDirection.OWED_BY_ME.title) }
                }

                LabeledInputField(
                    label = "Person's Name",
                    value = state.personName,
                    onValueChange = viewModel::onPersonNameChanged,
                    placeholder = "e.g. Priya"
                )
                LabeledInputField(
                    label = "Amount",
                    value = state.amount,
                    onValueChange = viewModel::onAmountChanged,
                    placeholder = "0",
                    leadingText = "₹",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                if (state.belowRepaid) {
                    Text(
                        "Already repaid ${CurrencyFormatter.format(state.amountRepaid)}; the amount cannot be lower.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                LabeledInputField(
                    label = "Note (optional)",
                    value = state.note,
                    onValueChange = viewModel::onNoteChanged,
                    placeholder = "e.g. Lunch money"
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
                    Text("Date", color = MaterialTheme.colorScheme.primary)
                    Text(formatDate(state.date), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Text(
                    text = recordingHint(state),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = { viewModel.save(onDone) },
                    enabled = state.canSave,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Save") }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = state.date.time)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { viewModel.onDateSelected(Date(it)) }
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

/** Says what saving will do to Transactions and the totals. */
private fun recordingHint(state: AddEditDebtUiState): String {
    if (state.isEditMode) {
        return if (state.hasOpeningEntry) {
            "Saving updates the entry recorded for this debt."
        } else {
            "This debt was added without an entry, so saving changes nothing in Transactions."
        }
    }
    val amount = state.amount.toDoubleOrNull()?.takeIf { it > 0 }?.let(CurrencyFormatter::format) ?: "the amount"
    return if (state.direction == DebtDirection.OWED_BY_ME) {
        "Records $amount as money you borrowed. Your balance goes up; it is not counted as income."
    } else {
        "Records $amount as money you lent. Your balance goes down; it is not counted as spending."
    }
}

private fun formatDate(date: Date): String = SimpleDateFormat("d MMM yyyy", Locale.US).format(date)
