package com.lazycoder.expensemonitor.ui.screens.backup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lazycoder.expensemonitor.data.backup.BackupData
import com.lazycoder.expensemonitor.data.preferences.UserPreferencesRepository
import com.lazycoder.expensemonitor.data.repository.BackupRepository
import com.lazycoder.expensemonitor.domain.BackupFrequency
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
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

data class AutoBackupUiState(
    val autoBackupEnabled: Boolean = false,
    val autoBackupFrequency: BackupFrequency = BackupFrequency.DAILY,
    val autoBackupHour: Int = 2,
    val autoBackupMinute: Int = 0,
    val autoBackupFolderUri: String? = null,
    val autoBackupLastSuccessAt: Long? = null
)

private data class AutoBackupToggles(val enabled: Boolean, val frequency: BackupFrequency, val hour: Int, val minute: Int)

private data class AutoBackupStatus(val folderUri: String?, val lastSuccessAt: Long?)

@HiltViewModel
class BackupRestoreViewModel @Inject constructor(
    private val backupRepository: BackupRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    // Only needed for import/decode — export-encoding now lives in
    // BackupRepository.exportJson(), shared with automatic backup.
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    private val _uiState = MutableStateFlow(BackupRestoreUiState())
    val uiState: StateFlow<BackupRestoreUiState> = _uiState.asStateFlow()

    val autoBackupUiState: StateFlow<AutoBackupUiState> = combine(
        combine(
            userPreferencesRepository.autoBackupEnabled,
            userPreferencesRepository.autoBackupFrequency,
            userPreferencesRepository.autoBackupTimeHour,
            userPreferencesRepository.autoBackupTimeMinute,
            ::AutoBackupToggles
        ),
        combine(
            userPreferencesRepository.autoBackupFolderUri,
            userPreferencesRepository.autoBackupLastSuccessAt,
            ::AutoBackupStatus
        )
    ) { toggles, status ->
        AutoBackupUiState(
            autoBackupEnabled = toggles.enabled,
            autoBackupFrequency = toggles.frequency,
            autoBackupHour = toggles.hour,
            autoBackupMinute = toggles.minute,
            autoBackupFolderUri = status.folderUri,
            autoBackupLastSuccessAt = status.lastSuccessAt
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AutoBackupUiState())

    private val _autoBackupFolderRevokedMessage = MutableStateFlow<String?>(null)
    val autoBackupFolderRevokedMessage: StateFlow<String?> = _autoBackupFolderRevokedMessage

    /** Auto-corrects the toggle back to off next time this screen appears if folder
     * access was revoked while backgrounded — same pattern SettingsViewModel uses for a
     * revoked notification permission. */
    fun onScreenEntered(backupFolderAccessible: Boolean) {
        if (!backupFolderAccessible && autoBackupUiState.value.autoBackupEnabled) {
            setAutoBackupEnabled(false)
            _autoBackupFolderRevokedMessage.value = "Backup folder is no longer accessible. Automatic backup was turned off — choose a folder again to re-enable it."
        }
    }

    fun dismissAutoBackupFolderRevokedMessage() {
        _autoBackupFolderRevokedMessage.value = null
    }

    fun setAutoBackupEnabled(enabled: Boolean) {
        viewModelScope.launch { userPreferencesRepository.setAutoBackupEnabled(enabled) }
    }

    fun onAutoBackupFrequencySelected(frequency: BackupFrequency) {
        viewModelScope.launch { userPreferencesRepository.setAutoBackupFrequency(frequency) }
    }

    fun onAutoBackupTimeSelected(hour: Int, minute: Int) {
        viewModelScope.launch { userPreferencesRepository.setAutoBackupTime(hour, minute) }
    }

    /** Called after a folder is chosen (or re-chosen) via OpenDocumentTree — also
     * enables the feature, since picking a folder is always in service of turning
     * automatic backup on (initial setup or recovering from a revoked folder). */
    fun onBackupFolderSelected(uri: String) {
        viewModelScope.launch {
            userPreferencesRepository.setAutoBackupFolderUri(uri)
            userPreferencesRepository.setAutoBackupEnabled(true)
        }
    }

    suspend fun buildExportPayload(): ExportPayload {
        val exported = backupRepository.exportJson()
        return ExportPayload(exported.filename, exported.json)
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
