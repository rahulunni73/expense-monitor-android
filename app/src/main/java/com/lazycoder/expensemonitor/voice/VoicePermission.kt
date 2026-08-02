package com.lazycoder.expensemonitor.voice

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

/** Mirrors notifications/NotificationPermission.kt's shape — a single source of truth
 * for "is RECORD_AUDIO granted", shared by AddEditTransactionScreen's mic entry point. */
fun hasRecordAudioPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
