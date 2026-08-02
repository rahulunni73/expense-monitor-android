package com.lazycoder.expensemonitor.ui.screens.backup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lazycoder.expensemonitor.data.backup.BackupData
import com.lazycoder.expensemonitor.data.repository.BackupRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

data class ImportPreview(val dateRangeLabel: String, val backupData: BackupData)

data class ExportPayload(val filename: String, val json: String)

data class BackupRestoreUiState(
    val pendingImport: ImportPreview? = null,
    val errorMessage: String? = null,
    val importCompleted: Boolean = false
)

@HiltViewModel
class BackupRestoreViewModel @Inject constructor(
    private val backupRepository: BackupRepository
) : ViewModel() {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    private val _uiState = MutableStateFlow(BackupRestoreUiState())
    val uiState: StateFlow<BackupRestoreUiState> = _uiState.asStateFlow()

    suspend fun buildExportPayload(): ExportPayload {
        val export = backupRepository.buildBackup()
        val filename = "ExpenseMonitor-Backup-${formatDate(export.startDate)}-to-${formatDate(export.endDate)}.json"
        return ExportPayload(filename, json.encodeToString(BackupData.serializer(), export.data))
    }

    fun onFilePicked(text: String) {
        val parsed = try {
            json.decodeFromString(BackupData.serializer(), text)
        } catch (e: Exception) {
            _uiState.update { it.copy(errorMessage = "This file isn't a valid backup.") }
            return
        }
        val (start, end) = backupRepository.computeDateRange(parsed)
        _uiState.update {
            it.copy(pendingImport = ImportPreview("${formatDate(start)} to ${formatDate(end)}", parsed))
        }
    }

    fun confirmImport() {
        val pending = _uiState.value.pendingImport ?: return
        viewModelScope.launch {
            backupRepository.restore(pending.backupData)
            _uiState.update { it.copy(pendingImport = null, importCompleted = true) }
        }
    }

    fun cancelImport() {
        _uiState.update { it.copy(pendingImport = null) }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun dismissImportCompleted() {
        _uiState.update { it.copy(importCompleted = false) }
    }
}

private fun formatDate(date: Date): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)
