package com.lazycoder.expensemonitor.notifications

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

/** Shared by SettingsScreen's toggle flow and EmiReminderWorker's fire-time check, so
 * both agree on what "granted" means instead of drifting. Below API 33 there's no
 * runtime notification permission at all, so it's trivially granted. */
fun hasNotificationPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
