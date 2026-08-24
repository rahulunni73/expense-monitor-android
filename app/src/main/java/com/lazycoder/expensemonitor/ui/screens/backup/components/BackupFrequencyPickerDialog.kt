package com.lazycoder.expensemonitor.ui.screens.backup.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lazycoder.expensemonitor.domain.BackupFrequency

private val FrequencyOptions = listOf(
    BackupFrequency.DAILY to "Daily",
    BackupFrequency.WEEKLY to "Weekly",
    BackupFrequency.MONTHLY to "Monthly"
)

/** Structural clone of Settings' LeadTimePickerDialog — tapping an option selects and
 * dismisses immediately, no separate confirm step needed for a 3-item list. */
@Composable
fun BackupFrequencyPickerDialog(
    selectedFrequency: BackupFrequency,
    onDismiss: () -> Unit,
    onSelect: (frequency: BackupFrequency) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Backup Frequency") },
        text = {
            Column {
                FrequencyOptions.forEach { (frequency, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelect(frequency)
                                onDismiss()
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = frequency == selectedFrequency, onClick = null)
                        Text(label, modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
