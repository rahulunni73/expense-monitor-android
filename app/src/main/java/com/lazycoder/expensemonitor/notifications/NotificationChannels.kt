package com.lazycoder.expensemonitor.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.content.getSystemService

const val EMI_REMINDERS_CHANNEL_ID = "emi_reminders"

/** minSdk is already 26 (O), so NotificationChannel is always available — no version
 * guard needed. */
object NotificationChannels {
    fun ensureCreated(context: Context) {
        val channel = NotificationChannel(
            EMI_REMINDERS_CHANNEL_ID,
            "EMI Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Reminders for upcoming and overdue loan, credit card, and chit fund payments"
        }
        context.getSystemService<NotificationManager>()?.createNotificationChannel(channel)
    }
}
