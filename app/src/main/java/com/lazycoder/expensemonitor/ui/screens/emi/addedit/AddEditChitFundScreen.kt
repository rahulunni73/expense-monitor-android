package com.lazycoder.expensemonitor.ui.screens.emi.addedit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import com.lazycoder.expensemonitor.domain.ChitDueDateMode
import com.lazycoder.expensemonitor.domain.ChitWeekOfMonth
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

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = state.dueDateMode == ChitDueDateMode.FIXED_DATE,
                        onClick = { viewModel.onDueDateModeChanged(ChitDueDateMode.FIXED_DATE) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) { Text("Fixed Date") }
                    SegmentedButton(
                        selected = state.dueDateMode == ChitDueDateMode.WEEKDAY_PATTERN,
                        onClick = { viewModel.onDueDateModeChanged(ChitDueDateMode.WEEKDAY_PATTERN) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                    ) { Text("Day of Week") }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                        .clickable { showDatePicker = true }
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (state.dueDateMode == ChitDueDateMode.FIXED_DATE) "First Contribution Due Date" else "Starting Month",
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        if (state.dueDateMode == ChitDueDateMode.FIXED_DATE) formatDate(state.startDate) else formatMonthYear(state.startDate),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (state.dueDateMode == ChitDueDateMode.WEEKDAY_PATTERN) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Week", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ChitWeekOfMonth.entries.forEach { week ->
                                FilterChip(
                                    selected = state.dueDateWeekOfMonth == week,
                                    onClick = { viewModel.onDueDateWeekOfMonthChanged(week) },
                                    label = { Text(weekOfMonthLabel(week)) }
                                )
                            }
                        }
                        Text("Day", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            weekdayOptions().forEach { (weekday, label) ->
                                FilterChip(
                                    selected = state.dueDateWeekday == weekday,
                                    onClick = { viewModel.onDueDateWeekdayChanged(weekday) },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }
                    Text(
                        text = "First contribution due ${formatDate(state.resolvedStartDate)}, repeating on the " +
                            "${weekOfMonthLabel(state.dueDateWeekOfMonth).lowercase()} " +
                            "${weekdayFullName(state.dueDateWeekday)} of each month after this one.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "Every contribution repeats on day ${dayOfMonth(state.startDate)} of each " +
                            "month after this one.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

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

private fun formatMonthYear(date: Date): String = SimpleDateFormat("MMMM yyyy", Locale.US).format(date)

private fun dayOfMonth(date: Date): Int = Calendar.getInstance().apply { time = date }.get(Calendar.DAY_OF_MONTH)

private fun weekOfMonthLabel(week: ChitWeekOfMonth): String = when (week) {
    ChitWeekOfMonth.FIRST -> "First"
    ChitWeekOfMonth.SECOND -> "Second"
    ChitWeekOfMonth.THIRD -> "Third"
    ChitWeekOfMonth.FOURTH -> "Fourth"
    ChitWeekOfMonth.LAST -> "Last"
}

/** Calendar.SUNDAY(1)..Calendar.SATURDAY(7) paired with short display labels, in
 * calendar week order. */
private fun weekdayOptions(): List<Pair<Int, String>> = listOf(
    Calendar.SUNDAY to "Sun",
    Calendar.MONDAY to "Mon",
    Calendar.TUESDAY to "Tue",
    Calendar.WEDNESDAY to "Wed",
    Calendar.THURSDAY to "Thu",
    Calendar.FRIDAY to "Fri",
    Calendar.SATURDAY to "Sat"
)

private fun weekdayFullName(weekday: Int): String = when (weekday) {
    Calendar.SUNDAY -> "Sunday"
    Calendar.MONDAY -> "Monday"
    Calendar.TUESDAY -> "Tuesday"
    Calendar.WEDNESDAY -> "Wednesday"
    Calendar.THURSDAY -> "Thursday"
    Calendar.FRIDAY -> "Friday"
    else -> "Saturday"
}
