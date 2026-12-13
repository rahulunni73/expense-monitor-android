package com.lazycoder.expensemonitor.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lazycoder.expensemonitor.ui.icons.CategoryIcons

/** Name field + optional description field + icon grid — shared by AddEditTransactionScreen's
 * inline "+ New" quick create (add-only) and Manage Categories (both add and edit, via
 * non-null initial values). */
@Composable
fun CategoryPickerDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, icon: String, description: String?) -> Unit,
    title: String = "New Category",
    confirmLabel: String = "Create",
    initialName: String = "",
    initialIcon: String = CategoryIcons.palette.first(),
    initialDescription: String = "",
    isNameTaken: (String) -> Boolean = { false }
) {
    var name by remember { mutableStateOf(initialName) }
    var selectedIcon by remember { mutableStateOf(initialIcon) }
    var description by remember { mutableStateOf(initialDescription) }
    val nameTaken = isNameTaken(name)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    isError = nameTaken,
                    supportingText = if (nameTaken) {
                        { Text("That name is already used here") }
                    } else {
                        null
                    }
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (optional)") },
                    modifier = Modifier.padding(top = 8.dp)
                )
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 48.dp),
                    modifier = Modifier
                        .height(160.dp)
                        .padding(top = 8.dp)
                ) {
                    items(CategoryIcons.palette) { identifier ->
                        IconButton(onClick = { selectedIcon = identifier }) {
                            Icon(
                                CategoryIcons.iconFor(identifier),
                                contentDescription = identifier,
                                tint = if (identifier == selectedIcon) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name, selectedIcon, description.trim().ifBlank { null }) },
                enabled = name.isNotBlank() && !nameTaken
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
