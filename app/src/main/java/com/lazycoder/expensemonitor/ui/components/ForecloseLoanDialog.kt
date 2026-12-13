package com.lazycoder.expensemonitor.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lazycoder.expensemonitor.ui.theme.ExpenseRed
import com.lazycoder.expensemonitor.util.CurrencyFormatter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Collects what's needed to foreclose (close early) a loan: the date, the outstanding
 * amount the lender quoted, and an optional separate processing/closure fee. The
 * foreclosure is final, so a second confirmation step spells that out before anything is
 * saved. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForecloseLoanDialog(
    loanName: String,
    startDate: Date,
    remainingBalance: Double,
    remainingInstallments: Int,
    onDismiss: () -> Unit,
    onConfirm: (date: Date, outstanding: Double, fee: Double) -> Unit
) {
    var date by remember { mutableStateOf(Date()) }
    var outstandingInput by remember { mutableStateOf("") }
    var feeInput by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }
    var showFinalConfirm by remember { mutableStateOf(false) }

    val outstanding = outstandingInput.toDoubleOrNull()?.takeIf { it > 0 }
    // Blank means no fee; anything typed must be a valid non-negative number.
    val fee = if (feeInput.isEmpty()) 0.0 else feeInput.toDoubleOrNull()?.takeIf { it >= 0 }
    val isValid = outstanding != null && fee != null
    val total = (outstanding ?: 0.0) + (fee ?: 0.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Foreclose Loan") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text("Closing $loanName early cancels the remaining installments. Enter what you paid the lender to close it.")
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Foreclosed on: ${formatDate(date)}")
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = outstandingInput,
                    onValueChange = { input -> outstandingInput = input.filter { it.isDigit() || it == '.' } },
                    label = { Text("Outstanding amount") },
                    leadingIcon = { Text("₹") },
                    supportingText = {
                        Text("For reference, the remaining installments add up to ${CurrencyFormatter.format(remainingBalance)}.")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = feeInput,
                    onValueChange = { input -> feeInput = input.filter { it.isDigit() || it == '.' } },
                    label = { Text("Processing / closure fee (optional)") },
                    leadingIcon = { Text("₹") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total paid to foreclose", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(CurrencyFormatter.format(total), fontWeight = FontWeight.Bold)
                }
                Text(
                    "Recorded in Transactions as a Loan EMI expense on that date.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { showFinalConfirm = true }, enabled = isValid) {
                Text("Foreclose", color = if (isValid) ExpenseRed else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = date.time,
            selectableDates = BetweenStartAndToday(startDate)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { date = Date(it) }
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

    if (showFinalConfirm && outstanding != null && fee != null) {
        AlertDialog(
            onDismissRequest = { showFinalConfirm = false },
            title = { Text("Foreclose this loan?") },
            text = {
                Text(
                    "This closes the loan, cancels $remainingInstallments remaining installments and records " +
                        "${CurrencyFormatter.format(total)} as an expense. It can't be undone."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showFinalConfirm = false
                    onConfirm(date, outstanding, fee)
                }) { Text("Foreclose", color = ExpenseRed) }
            },
            dismissButton = {
                TextButton(onClick = { showFinalConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
private class BetweenStartAndToday(private val startDate: Date) : SelectableDates {
    override fun isSelectableDate(utcTimeMillis: Long): Boolean =
        utcTimeMillis >= startOfDayUtcMillis(startDate) && utcTimeMillis <= endOfTodayUtcMillis()

    private fun startOfDayUtcMillis(date: Date): Long {
        val local = Calendar.getInstance().apply { time = date }
        return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
        }.timeInMillis
    }

    private fun endOfTodayUtcMillis(): Long = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
        set(Calendar.MILLISECOND, 999)
    }.timeInMillis
}

private fun formatDate(date: Date): String = SimpleDateFormat("d MMM yyyy", Locale.US).format(date)
