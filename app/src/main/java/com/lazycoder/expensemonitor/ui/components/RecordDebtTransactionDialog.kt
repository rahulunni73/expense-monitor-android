package com.lazycoder.expensemonitor.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.lazycoder.expensemonitor.data.local.entity.DebtDirection
import com.lazycoder.expensemonitor.util.CurrencyFormatter

/** A second, distinct confirmation step after LogRepaymentDialog — Debts are an optional
 * module separate from the Transactions ledger, so linking a repayment to a real
 * Transaction stays opt-in per repayment rather than automatic. */
@Composable
fun RecordDebtTransactionDialog(
    amount: Double,
    direction: DebtDirection,
    onDismiss: () -> Unit,
    onResult: (recordTransaction: Boolean) -> Unit
) {
    val kind = if (direction == DebtDirection.OWED_BY_ME) "Expense" else "Income"
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Transaction?") },
        text = {
            Text("Also record ${CurrencyFormatter.format(amount)} as an $kind transaction today?")
        },
        confirmButton = {
            TextButton(onClick = { onResult(true) }) { Text("Record") }
        },
        dismissButton = {
            TextButton(onClick = { onResult(false) }) { Text("Skip") }
        }
    )
}
