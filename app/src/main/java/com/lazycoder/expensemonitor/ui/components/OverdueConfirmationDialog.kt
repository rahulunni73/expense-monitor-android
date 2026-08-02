package com.lazycoder.expensemonitor.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Shown when marking an OVERDUE installment paid — asks for the actual paid date and
 * an optional late penalty, per spec §5.6. Penalties are never auto-computed, only ever
 * what's typed here. Shared between Loan and Chit Fund detail screens.
 *
 * Matches iOS exactly: the date defaults to the installment's own due date (not today),
 * only past-or-today dates are selectable, "is this actually late" is recomputed live by
 * comparing the selected date against the due date (not taken from the precomputed
 * OVERDUE status), and the penalty field only appears once that live comparison is true —
 * so opening the dialog and confirming immediately, without touching the date, records a
 * zero-penalty on-time-as-of-the-due-date payment. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OverdueConfirmationDialog(
    dueDate: Date,
    onDismiss: () -> Unit,
    onConfirm: (paidDate: Date, penalty: Double) -> Unit
) {
    var paidDate by remember { mutableStateOf(dueDate) }
    var penaltyInput by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }
    val isLate = startOfDay(paidDate).after(startOfDay(dueDate))

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Confirm Overdue Payment") },
        text = {
            Column {
                Text("This installment is overdue. Confirm when it was actually paid, and an optional late penalty.")
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Paid on: ${formatDate(paidDate)}")
                }
                if (isLate) {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = penaltyInput,
                        onValueChange = { input -> penaltyInput = input.filter { it.isDigit() || it == '.' } },
                        label = { Text("Late penalty (optional)") },
                        leadingIcon = { Text("₹") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val penalty = if (isLate) penaltyInput.toDoubleOrNull() ?: 0.0 else 0.0
                onConfirm(paidDate, penalty)
            }) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = paidDate.time,
            selectableDates = TodayOrEarlier
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { paidDate = Date(it) }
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

@OptIn(ExperimentalMaterial3Api::class)
private object TodayOrEarlier : SelectableDates {
    override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis <= endOfTodayUtcMillis()

    private fun endOfTodayUtcMillis(): Long = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
        set(Calendar.MILLISECOND, 999)
    }.timeInMillis
}

private fun startOfDay(date: Date): Date = Calendar.getInstance().apply {
    time = date
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.time

private fun formatDate(date: Date): String = SimpleDateFormat("d MMM yyyy", Locale.US).format(date)
