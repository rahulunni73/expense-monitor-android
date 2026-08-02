package com.lazycoder.expensemonitor.ui.screens.emi.addedit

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
import com.lazycoder.expensemonitor.data.local.entity.LoanType
import com.lazycoder.expensemonitor.ui.components.CancelHeader
import com.lazycoder.expensemonitor.ui.components.LabeledInputField
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditLoanScreen(
    onDone: () -> Unit,
    onBack: () -> Unit,
    viewModel: AddEditLoanViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var showDatePicker by remember { mutableStateOf(false) }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            CancelHeader(title = if (state.isEditMode) "Edit Loan" else "Add Loan", onCancel = onBack)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = state.type == LoanType.LOAN,
                        onClick = { viewModel.onTypeSelected(LoanType.LOAN) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) { Text("Loan") }
                    SegmentedButton(
                        selected = state.type == LoanType.CREDIT_CARD,
                        onClick = { viewModel.onTypeSelected(LoanType.CREDIT_CARD) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                    ) { Text("Credit Card") }
                }

                LabeledInputField(
                    label = "Name",
                    value = state.name,
                    onValueChange = viewModel::onNameChanged,
                    placeholder = "e.g. Home Loan"
                )
                LabeledInputField(
                    label = "Lender (optional)",
                    value = state.lender,
                    onValueChange = viewModel::onLenderChanged,
                    placeholder = "e.g. HDFC Bank"
                )
                LabeledInputField(
                    label = "Loan Amount",
                    value = state.principalAmount,
                    onValueChange = viewModel::onPrincipalAmountChanged,
                    placeholder = "0",
                    leadingText = "₹",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                LabeledInputField(
                    label = "Installment Amount",
                    value = state.installmentAmount,
                    onValueChange = viewModel::onInstallmentAmountChanged,
                    placeholder = "0",
                    leadingText = "₹",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                LabeledInputField(
                    label = "Number of Installments",
                    value = state.numberOfInstallments,
                    onValueChange = viewModel::onNumberOfInstallmentsChanged,
                    placeholder = "e.g. 24",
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
                    Text("First EMI Due Date", color = MaterialTheme.colorScheme.primary)
                    Text(formatDate(state.startDate), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(
                    text = "Every installment repeats on day ${dayOfMonth(state.startDate)} of each " +
                        "month after this one.",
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
