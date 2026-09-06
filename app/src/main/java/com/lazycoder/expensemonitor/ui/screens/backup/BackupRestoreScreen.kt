package com.lazycoder.expensemonitor.ui.screens.backup

import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.documentfile.provider.DocumentFile
import androidx.hilt.navigation.compose.hiltViewModel
import com.lazycoder.expensemonitor.domain.BackupFrequency
import com.lazycoder.expensemonitor.ui.screens.backup.components.BackupFrequencyPickerDialog
import com.lazycoder.expensemonitor.ui.screens.settings.components.ReminderTimePickerDialog
import com.lazycoder.expensemonitor.ui.theme.ExpenseRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupRestoreScreen(
    onBack: () -> Unit,
    viewModel: BackupRestoreViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val autoBackupState by viewModel.autoBackupUiState.collectAsState()
    val autoBackupFolderRevokedMessage by viewModel.autoBackupFolderRevokedMessage.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pendingExportJson by remember { mutableStateOf<String?>(null) }
    var showBackupFrequencyDialog by remember { mutableStateOf(false) }
    var showBackupTimeDialog by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val json = pendingExportJson
        if (uri != null && json != null) {
            context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
        }
        pendingExportJson = null
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            if (text != null) viewModel.onFilePicked(text)
        }
    }

    // Best-effort hint to open the picker inside "Documents" instead of at the storage
    // volume's root — SAF refuses to grant tree access to certain root-level locations
    // ("Can't use this folder... choose another folder"), and landing there by default
    // makes the picker look broken rather than just needing a subfolder. Not a documented
    // public contract (it addresses the stock DocumentsUI provider directly), so on an
    // OEM picker that doesn't recognize this URI it simply falls back to the default
    // starting location — never crashes.
    val initialFolderPickerUri = remember {
        Uri.parse("content://com.android.externalstorage.documents/document/primary:Documents")
    }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
                viewModel.onBackupFolderSelected(uri.toString())
            } catch (e: SecurityException) {
                Log.e("BackupRestoreScreen", "takePersistableUriPermission failed for $uri", e)
            }
        }
    }

    // Re-runs whenever the persisted folder Uri changes (including the very first time it
    // loads from DataStore) — validates it's still writable and auto-corrects the toggle
    // if access was revoked while backgrounded.
    LaunchedEffect(autoBackupState.autoBackupFolderUri) {
        val folderUri = autoBackupState.autoBackupFolderUri
        val accessible = folderUri == null || DocumentFile.fromTreeUri(context, folderUri.toUri())?.canWrite() == true
        viewModel.onScreenEntered(accessible)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Backup & Restore") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Card(
                onClick = {
                    scope.launch {
                        val payload = viewModel.buildExportPayload()
                        pendingExportJson = payload.json
                        exportLauncher.launch(payload.filename)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Export Backup", fontWeight = FontWeight.Bold)
                    Text(
                        "Save all your data as a JSON file — you choose where it's saved",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Card(
                onClick = { importLauncher.launch(arrayOf("application/json")) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Import Backup", fontWeight = FontWeight.Bold)
                    Text(
                        "Restore from a previously exported file — this permanently replaces all existing data",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "Automatic Backup",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
            )
            Card(modifier = Modifier.fillMaxWidth()) {
                Column {
                    BackupSettingsRow(label = "Automatic Backup") {
                        Switch(
                            checked = autoBackupState.autoBackupEnabled,
                            onCheckedChange = { checked ->
                                if (checked) {
                                    if (autoBackupState.autoBackupFolderUri != null) {
                                        viewModel.setAutoBackupEnabled(true)
                                    } else {
                                        folderPickerLauncher.launch(initialFolderPickerUri)
                                    }
                                } else {
                                    viewModel.setAutoBackupEnabled(false)
                                }
                            }
                        )
                    }
                    if (autoBackupState.autoBackupEnabled) {
                        HorizontalDivider()
                        BackupSettingsRow(label = "Backup Folder", onClick = { folderPickerLauncher.launch(initialFolderPickerUri) }) {
                            Text("Change", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        HorizontalDivider()
                        BackupSettingsRow(label = "Frequency", onClick = { showBackupFrequencyDialog = true }) {
                            Text(backupFrequencyLabel(autoBackupState.autoBackupFrequency), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        HorizontalDivider()
                        BackupSettingsRow(label = "Backup Time", onClick = { showBackupTimeDialog = true }) {
                            Text(reminderTimeLabel(autoBackupState.autoBackupHour, autoBackupState.autoBackupMinute), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        HorizontalDivider()
                        BackupSettingsRow(label = "Last Backup") {
                            Text(lastBackupLabel(autoBackupState.autoBackupLastSuccessAt), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            Text(
                text = "Runs even if the app is closed or removed from recents. If you Force Stop " +
                    "ExpenseMonitor from Android Settings, automatic backups pause until you open the app again.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp, bottom = 20.dp)
            )
        }
    }

    state.pendingImport?.let { preview ->
        AlertDialog(
            onDismissRequest = viewModel::cancelImport,
            title = { Text("Import Backup?") },
            text = {
                Text(
                    "This will import data from ${preview.dateRangeLabel} and permanently replace " +
                        "everything currently on this device. This can't be undone."
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::confirmImport) { Text("Import", color = ExpenseRed) }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelImport) { Text("Cancel") }
            }
        )
    }

    state.errorMessage?.let { message ->
        AlertDialog(
            onDismissRequest = viewModel::dismissError,
            title = { Text("Import Failed") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = viewModel::dismissError) { Text("OK") }
            }
        )
    }

    if (state.importCompleted) {
        AlertDialog(
            onDismissRequest = viewModel::dismissImportCompleted,
            title = { Text("Import Complete") },
            text = { Text("Your data has been restored.") },
            confirmButton = {
                TextButton(onClick = viewModel::dismissImportCompleted) { Text("OK") }
            }
        )
    }

    if (showBackupFrequencyDialog) {
        BackupFrequencyPickerDialog(
            selectedFrequency = autoBackupState.autoBackupFrequency,
            onDismiss = { showBackupFrequencyDialog = false },
            onSelect = viewModel::onAutoBackupFrequencySelected
        )
    }

    if (showBackupTimeDialog) {
        ReminderTimePickerDialog(
            initialHour = autoBackupState.autoBackupHour,
            initialMinute = autoBackupState.autoBackupMinute,
            onDismiss = { showBackupTimeDialog = false },
            onConfirm = { hour, minute ->
                viewModel.onAutoBackupTimeSelected(hour, minute)
                showBackupTimeDialog = false
            }
        )
    }

    autoBackupFolderRevokedMessage?.let { message ->
        AlertDialog(
            onDismissRequest = viewModel::dismissAutoBackupFolderRevokedMessage,
            title = { Text("Automatic Backup Disabled") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = viewModel::dismissAutoBackupFolderRevokedMessage) { Text("OK") }
            }
        )
    }
}

@Composable
private fun BackupSettingsRow(
    label: String,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label)
        trailing()
    }
}

private fun backupFrequencyLabel(frequency: BackupFrequency): String = when (frequency) {
    BackupFrequency.DAILY -> "Daily"
    BackupFrequency.WEEKLY -> "Weekly"
    BackupFrequency.MONTHLY -> "Monthly"
}

private fun reminderTimeLabel(hour: Int, minute: Int): String {
    val period = if (hour < 12) "AM" else "PM"
    val hour12 = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    return "%d:%02d %s".format(hour12, minute, period)
}

private fun lastBackupLabel(epochMillis: Long?): String {
    if (epochMillis == null) return "Never"
    return SimpleDateFormat("MMM d, yyyy 'at' h:mm a", Locale.US).format(Date(epochMillis))
}
