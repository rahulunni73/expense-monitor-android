package com.lazycoder.expensemonitor.notifications

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.lazycoder.expensemonitor.data.preferences.UserPreferencesRepository
import com.lazycoder.expensemonitor.domain.BackupFrequency
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import java.util.Date
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn

private const val BACKUP_TAG = "auto_backup"
private const val BACKUP_WORK_NAME = "auto_backup"

private data class BackupSettings(
    val enabled: Boolean,
    val frequency: BackupFrequency,
    val hour: Int,
    val minute: Int
)

/** Schedules automatic backups the same way EmiReminderScheduler schedules payment
 * reminders — a self-rescheduling OneTimeWorkRequest, not PeriodicWorkRequest (this app
 * has no precedent for periodic work, and the one-shot-chain idiom already proven here
 * handles Doze/exact-timing limitations the same self-healing way). Unlike EMI reminders,
 * there's no reactive "data changed" trigger for a calendar-driven backup — schedule()
 * always does a full cancel-and-recompute (never diff/patch) whenever settings change or
 * the app comes to the foreground, and AutoBackupWorker itself also calls rebuildNow() as
 * the very last thing it does (in a finally block, after any real work), so the *next*
 * backup is always re-enqueued regardless of whether the current run's actual write
 * succeeds — calling this any earlier races WorkManager's own bookkeeping and can
 * self-cancel the run that triggered it, since REPLACE cancels RUNNING work too. */
@Singleton
class AutoBackupScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userPreferencesRepository: UserPreferencesRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val foregroundTrigger = MutableSharedFlow<Unit>(replay = 1).apply { tryEmit(Unit) }

    fun start() {
        val settingsFlow = combine(
            userPreferencesRepository.autoBackupEnabled,
            userPreferencesRepository.autoBackupFrequency,
            userPreferencesRepository.autoBackupTimeHour,
            userPreferencesRepository.autoBackupTimeMinute,
            ::BackupSettings
        )
        combine(settingsFlow, foregroundTrigger) { settings, _ ->
            schedule(settings)
        }.launchIn(scope)
    }

    /** Also called from inside AutoBackupWorker.doWork() itself, so the next run is
     * always recomputed as part of every execution, not just from Settings changes or
     * app foreground. Safe to call redundantly — enqueueUniqueWork(..., REPLACE, ...)
     * makes this idempotent, and it always recomputes from the current wall-clock time. */
    fun rebuildNow() {
        foregroundTrigger.tryEmit(Unit)
    }

    private fun schedule(settings: BackupSettings) {
        WorkManager.getInstance(context).cancelAllWorkByTag(BACKUP_TAG)
        if (!settings.enabled) return

        val triggerTime = nextTriggerTime(settings.frequency, settings.hour, settings.minute)
        val request = OneTimeWorkRequestBuilder<AutoBackupWorker>()
            .setInitialDelay(triggerTime.time - System.currentTimeMillis(), TimeUnit.MILLISECONDS)
            .addTag(BACKUP_TAG)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(BACKUP_WORK_NAME, ExistingWorkPolicy.REPLACE, request)
    }

    /** Computes the next occurrence of `hour:minute` strictly after `now` for the given
     * frequency. Monthly uses the same Calendar.add(Calendar.MONTH, ...) idiom
     * InstallmentScheduler.dueDate() already relies on elsewhere in this codebase,
     * including its day-of-month clamping for shorter months — deliberately not a fixed
     * 30-day approximation. */
    internal fun nextTriggerTime(frequency: BackupFrequency, hour: Int, minute: Int, now: Date = Date()): Date {
        val candidate = Calendar.getInstance().apply {
            time = now
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (!candidate.time.after(now)) {
            when (frequency) {
                BackupFrequency.DAILY -> candidate.add(Calendar.DAY_OF_MONTH, 1)
                BackupFrequency.WEEKLY -> candidate.add(Calendar.WEEK_OF_YEAR, 1)
                BackupFrequency.MONTHLY -> candidate.add(Calendar.MONTH, 1)
            }
        }
        return candidate.time
    }
}
