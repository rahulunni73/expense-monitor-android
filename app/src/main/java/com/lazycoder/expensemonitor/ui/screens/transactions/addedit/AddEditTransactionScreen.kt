package com.lazycoder.expensemonitor.ui.screens.transactions.addedit

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import com.lazycoder.expensemonitor.ui.components.CategoryIconChip
import com.lazycoder.expensemonitor.ui.components.CategoryPickerDialog
import com.lazycoder.expensemonitor.ui.components.VoiceCaptureDialog
import com.lazycoder.expensemonitor.ui.theme.ExpenseRed
import com.lazycoder.expensemonitor.voice.hasRecordAudioPermission
import com.lazycoder.expensemonitor.voice.rememberVoiceRecognizerState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTransactionScreen(
    onDone: () -> Unit,
    onBack: () -> Unit,
    viewModel: AddEditTransactionViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var showDatePicker by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var showVoiceDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val voiceRecognizerState = rememberVoiceRecognizerState()
    fun startVoiceCapture() {
        showVoiceDialog = true
        voiceRecognizerState.start(onResult = { transcript ->
            viewModel.onVoiceTranscript(transcript)
            showVoiceDialog = false
        })
    }
    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) startVoiceCapture() }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when {
                            state.debtEntry != null -> "Transaction"
                            state.isEditMode -> "Edit Transaction"
                            else -> "Add Transaction"
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (state.debtEntry != null) {
                        // Nothing to do here: it is managed from Debts.
                    } else if (state.isEditMode) {
                        IconButton(onClick = { showDeleteConfirm = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete transaction", tint = ExpenseRed)
                        }
                    } else {
                        IconButton(onClick = {
                            if (hasRecordAudioPermission(context)) {
                                startVoiceCapture()
                            } else {
                                recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }) {
                            Icon(Icons.Filled.Mic, contentDescription = "Voice entry")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        state.debtEntry?.let { entry ->
            DebtEntryDetails(entry, modifier = Modifier.padding(innerPadding))
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                // Tapping anywhere outside the note field (or any other focusable) clears
                // focus and dismisses the keyboard — child clickables (category chips,
                // keypad buttons) consume their own taps first, so this only fires for
                // taps that land on empty space.
                .pointerInput(Unit) {
                    detectTapGestures(onTap = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    })
                }
        ) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                SegmentedButton(
                    selected = state.type == CategoryType.EXPENSE,
                    onClick = { viewModel.onTypeSelected(CategoryType.EXPENSE) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) { Text("Expense") }
                SegmentedButton(
                    selected = state.type == CategoryType.INCOME,
                    onClick = { viewModel.onTypeSelected(CategoryType.INCOME) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) { Text("Income") }
            }

            // Stage 1: category grid — the only scrollable region, filling the space
            // between the fixed type picker above and the fixed keypad panel below.
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.categoriesForType, key = { it.id }) { category ->
                    CategoryIconChip(
                        category = category,
                        selected = state.selectedMain?.id == category.id,
                        onClick = { viewModel.onCategorySelected(category) }
                    )
                }
                // Expense main categories are fixed; "New" is in the subcategory row.
                if (state.type == CategoryType.INCOME) {
                    item {
                        NewCategoryChip(onClick = { showAddCategoryDialog = true })
                    }
                }
            }

            // Stage 2: amount + note + keypad — fixed at the bottom, revealed once a
            // category is selected, or once a voice transcript has been applied (which
            // can populate amount/note without ever matching a category).
            AnimatedVisibility(visible = state.selectedCategory != null || state.hasAppliedVoiceEntry) {
                Column {
                    Text(
                        text = "₹${state.displayAmount}",
                        style = MaterialTheme.typography.displayMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    )

                    state.subcategoryParent?.let { main ->
                        Text(
                            text = if (state.subcategoryRequired) "${main.name}: choose one" else "${main.name} (optional)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(state.subcategories, key = { it.id }) { subcategory ->
                                FilterChip(
                                    selected = state.selectedCategory?.id == subcategory.id,
                                    onClick = { viewModel.onSubcategoryToggled(subcategory) },
                                    label = { Text(subcategory.name) }
                                )
                            }
                            item(key = "new-subcategory") {
                                AssistChip(
                                    onClick = { showAddCategoryDialog = true },
                                    label = { Text("New") },
                                    leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null) }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = state.note,
                        onValueChange = viewModel::onNoteChanged,
                        label = { Text("What was this for?") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    )

                    AmountKeypad(
                        dateLabel = formatDateLabel(state.date),
                        hasPendingOperation = state.hasPendingOperation,
                        onDigit = viewModel::onDigitPressed,
                        onDecimal = viewModel::onDecimalPressed,
                        onBackspace = viewModel::onBackspacePressed,
                        onOperator = viewModel::onOperatorPressed,
                        onDatePressed = { showDatePicker = true },
                        onEquals = viewModel::onEqualsPressed,
                        onSubmit = { viewModel.save(onDone) },
                        submitEnabled = state.canSave,
                        modifier = Modifier.padding(16.dp)
                    )
                }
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

    if (showAddCategoryDialog) {
        CategoryPickerDialog(
            title = if (state.subcategoryParentIdForNew == null) "New Category" else "New Subcategory",
            isNameTaken = state::isNameTaken,
            onDismiss = { showAddCategoryDialog = false },
            onConfirm = { name, icon, description ->
                viewModel.onCreateCategory(name, icon, description)
                showAddCategoryDialog = false
            }
        )
    }

    if (showVoiceDialog) {
        VoiceCaptureDialog(
            state = voiceRecognizerState,
            onStop = { voiceRecognizerState.stop() },
            onRetry = { startVoiceCapture() },
            onDismiss = { showVoiceDialog = false }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete this transaction?") },
            text = { Text("This can't be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    viewModel.deleteTransaction(onDeleted = onBack)
                }) { Text("Delete", color = ExpenseRed) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

private fun formatDateLabel(date: Date): String {
    val today = Calendar.getInstance()
    val target = Calendar.getInstance().apply { time = date }
    val isToday = today.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
        today.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)
    return if (isToday) "Today" else SimpleDateFormat("d MMM", Locale.US).format(date)
}

@Composable
private fun DebtEntryDetails(entry: Transaction, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("₹${formatAmountText(entry.amount)}", style = MaterialTheme.typography.displayMedium)
        Text(entry.title, style = MaterialTheme.typography.titleMedium)
        Text(
            "${entry.category} · ${SimpleDateFormat("d MMM yyyy", Locale.US).format(entry.date)}",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            "Manage this from Debts.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}

private fun formatAmountText(amount: Double): String =
    if (amount == amount.toLong().toDouble()) amount.toLong().toString() else amount.toString()

@Composable
private fun NewCategoryChip(onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.size(56.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Add, contentDescription = "New category")
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text("New", style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun AmountKeypad(
    dateLabel: String,
    hasPendingOperation: Boolean,
    onDigit: (Char) -> Unit,
    onDecimal: () -> Unit,
    onBackspace: () -> Unit,
    onOperator: (Char) -> Unit,
    onDatePressed: () -> Unit,
    onEquals: () -> Unit,
    onSubmit: () -> Unit,
    submitEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        KeypadRow {
            KeypadKey(label = "7", onClick = { onDigit('7') })
            KeypadKey(label = "8", onClick = { onDigit('8') })
            KeypadKey(label = "9", onClick = { onDigit('9') })
            KeypadDateKey(label = dateLabel, onClick = onDatePressed)
        }
        KeypadRow {
            KeypadKey(label = "4", onClick = { onDigit('4') })
            KeypadKey(label = "5", onClick = { onDigit('5') })
            KeypadKey(label = "6", onClick = { onDigit('6') })
            KeypadKey(label = "+", onClick = { onOperator('+') })
        }
        KeypadRow {
            KeypadKey(label = "1", onClick = { onDigit('1') })
            KeypadKey(label = "2", onClick = { onDigit('2') })
            KeypadKey(label = "3", onClick = { onDigit('3') })
            KeypadKey(label = "−", onClick = { onOperator('-') })
        }
        KeypadRow {
            KeypadKey(label = ".", onClick = onDecimal)
            KeypadKey(label = "0", onClick = { onDigit('0') })
            KeypadIconKey(
                icon = Icons.AutoMirrored.Filled.Backspace,
                contentDescription = "Backspace",
                onClick = onBackspace
            )
            if (hasPendingOperation) {
                KeypadFilledKey(onClick = onEquals) {
                    Text("=", style = MaterialTheme.typography.titleMedium)
                }
            } else {
                KeypadFilledKey(enabled = submitEnabled, onClick = onSubmit) {
                    Icon(Icons.Filled.Check, contentDescription = "Save")
                }
            }
        }
    }
}

private val KeypadKeySize = 60.dp

@Composable
private fun KeypadRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        content = content
    )
}

@Composable
private fun KeypadKey(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        shape = CircleShape,
        contentPadding = PaddingValues(0.dp),
        modifier = modifier.size(KeypadKeySize)
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun KeypadIconKey(
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        contentPadding = PaddingValues(0.dp),
        modifier = modifier.size(KeypadKeySize)
    ) {
        Icon(icon, contentDescription = contentDescription)
    }
}

@Composable
private fun KeypadFilledKey(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        contentPadding = PaddingValues(0.dp),
        modifier = modifier.size(KeypadKeySize)
    ) {
        content()
    }
}

@Composable
private fun KeypadDateKey(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        shape = CircleShape,
        contentPadding = PaddingValues(4.dp),
        modifier = modifier.size(KeypadKeySize)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Filled.CalendarToday, contentDescription = null, modifier = Modifier.size(14.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }
    }
}

