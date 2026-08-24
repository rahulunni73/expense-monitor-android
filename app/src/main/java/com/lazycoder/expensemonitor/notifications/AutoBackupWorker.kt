package com.lazycoder.expensemonitor.notifications

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.net.toUri
import androidx.documentfile.provider.DocumentFile
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.lazycoder.expensemonitor.MainActivity
import com.lazycoder.expensemonitor.R
import com.lazycoder.expensemonitor.data.preferences.UserPreferencesRepository
import com.lazycoder.expensemonitor.data.repository.BackupRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

/** Unlike EmiReminderWorker, this Worker must run real repository + file I/O inside
 * doWork() — there's no reactive scheduler process that can precompute the payload ahead
 * of time for a purely calendar-driven trigger — so it needs genuine Hilt injection via
 * @HiltWorker/@AssistedInject (see ExpenseMonitorApp's Configuration.Provider wiring). */
@HiltWorker
class AutoBackupWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val backupRepository: BackupRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val autoBackupScheduler: AutoBackupScheduler
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // Reschedule the next run last, not first — enqueueUniqueWork(..., REPLACE, ...)
        // cancels ANY existing work under the same unique name, RUNNING included. Calling
        // this before doing any real work raced the async scheduler trigger straight back
        // into WorkManager, which cancelled this very execution before it could do
        // anything (confirmed via WorkerStoppedException in production logs). Running it
        // in a finally block after the real I/O below still guarantees the next backup is
        // always re-enqueued regardless of outcome, but gives WorkManager's own completion
        // bookkeeping for this request a decisive head start over the reschedule trigger.
        try {
            return runBackup()
        } finally {
            autoBackupScheduler.rebuildNow()
        }
    }

    private suspend fun runBackup(): Result {
        if (!userPreferencesRepository.autoBackupEnabled.first()) return Result.success()

        val folderUriString = userPreferencesRepository.autoBackupFolderUri.first()
            ?: return failAndNotify("No backup folder selected.")

        val folder = DocumentFile.fromTreeUri(applicationContext, folderUriString.toUri())
        if (folder == null || !folder.exists() || !folder.canWrite()) {
            // Folder access revoked while backgrounded — disable the toggle so Settings
            // reflects reality (mirrors SettingsViewModel's own notification-permission
            // auto-correct), then surface it instead of silently retrying against a dead Uri.
            userPreferencesRepository.setAutoBackupEnabled(false)
            return failAndNotify("Backup folder is no longer accessible. Choose a folder again in Settings.")
        }

        return try {
            val exported = backupRepository.exportJson()
            val newFile = folder.createFile("application/json", exported.filename)
                ?: return failAndNotify("Couldn't create backup file.")
            val wrote = applicationContext.contentResolver.openOutputStream(newFile.uri)?.use {
                it.write(exported.json.toByteArray())
                true
            } ?: false
            if (!wrote) return failAndNotify("Couldn't write backup file.")

            pruneOldBackups(folder)
            userPreferencesRepository.setAutoBackupLastSuccessAt(System.currentTimeMillis())
            Result.success()
        } catch (e: Exception) {
            failAndNotify("Automatic backup failed: ${e.message ?: "unknown error"}")
        }
    }

    /** Deletes the oldest files beyond RETENTION_COUNT. The filename convention
     * ("ExpenseMonitor-Backup-<start>-to-<end>.json") sorts chronologically as a plain
     * string, so no extra lastModified() metadata read is needed. */
    private fun pruneOldBackups(folder: DocumentFile) {
        val backups = folder.listFiles()
            .filter { it.name?.startsWith(BACKUP_FILENAME_PREFIX) == true && it.name?.endsWith(".json") == true }
            .sortedBy { it.name }
        if (backups.size > RETENTION_COUNT) {
            backups.take(backups.size - RETENTION_COUNT).forEach { it.delete() }
        }
    }

    private fun failAndNotify(message: String): Result {
        postFailureNotification(message)
        return Result.failure()
    }

    private fun postFailureNotification(message: String) {
        if (!hasNotificationPermission(applicationContext)) return

        val contentIntent = PendingIntent.getActivity(
            applicationContext,
            NOTIFICATION_ID,
            Intent(applicationContext, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, AUTO_BACKUP_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Automatic Backup Failed")
            .setContentText(message)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(NOTIFICATION_ID, notification)
    }

    companion object {
        private const val RETENTION_COUNT = 5
        private const val BACKUP_FILENAME_PREFIX = "ExpenseMonitor-Backup-"
        private const val NOTIFICATION_ID = 9001
    }
}
