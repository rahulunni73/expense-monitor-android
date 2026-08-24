package com.lazycoder.expensemonitor.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.content.getSystemService

const val EMI_REMINDERS_CHANNEL_ID = "emi_reminders"
const val AUTO_BACKUP_CHANNEL_ID = "auto_backup"

/** minSdk is already 26 (O), so NotificationChannel is always available — no version
 * guard needed. */
object NotificationChannels {
    fun ensureCreated(context: Context) {
        val emiChannel = NotificationChannel(
            EMI_REMINDERS_CHANNEL_ID,
            "EMI Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Reminders for upcoming and overdue loan, credit card, and chit fund payments"
        }
        // Failure-only by design (see AutoBackupWorker) — a successful automatic backup
        // never posts a notification, so this channel only ever fires when something
        // needs the user's attention (folder access revoked, write failure, etc.).
        val backupChannel = NotificationChannel(
            AUTO_BACKUP_CHANNEL_ID,
            "Automatic Backup",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Alerts when a scheduled automatic backup fails"
        }
        val manager = context.getSystemService<NotificationManager>()
        manager?.createNotificationChannel(emiChannel)
        manager?.createNotificationChannel(backupChannel)
    }
}
