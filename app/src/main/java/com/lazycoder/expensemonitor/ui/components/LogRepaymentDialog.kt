package com.lazycoder.expensemonitor.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

/** Logs a Debt repayment — pre-fills the full remaining amount (editable down for a
 * partial payment), structurally modeled on OverdueConfirmationDialog. No date input:
 * unlike EMI installments, a Debt repayment doesn't need a "when was it actually paid"
 * distinction, it's just logged as of now. */
@Composable
fun LogRepaymentDialog(
    remainingAmount: Double,
    onDismiss: () -> Unit,
    onConfirm: (amount: Double) -> Unit
) {
    var amountInput by remember { mutableStateOf(formatAmount(remainingAmount)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Repayment") },
        text = {
            OutlinedTextField(
                value = amountInput,
                onValueChange = { input -> amountInput = input.filter { it.isDigit() || it == '.' } },
                label = { Text("Amount") },
                leadingIcon = { Text("₹") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = {
                val amount = amountInput.toDoubleOrNull() ?: return@TextButton
                if (amount > 0) onConfirm(amount)
            }) { Text("Confirm") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun formatAmount(amount: Double): String =
    if (amount == amount.toLong().toDouble()) amount.toLong().toString() else amount.toString()
