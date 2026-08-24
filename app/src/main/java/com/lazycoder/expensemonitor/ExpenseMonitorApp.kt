package com.lazycoder.expensemonitor

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.work.Configuration
import com.lazycoder.expensemonitor.applock.AppLockController
import com.lazycoder.expensemonitor.data.CategoryTaxonomyMigration
import com.lazycoder.expensemonitor.notifications.AutoBackupScheduler
import com.lazycoder.expensemonitor.notifications.EmiReminderScheduler
import com.lazycoder.expensemonitor.notifications.NotificationChannels
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@HiltAndroidApp
class ExpenseMonitorApp : Application(), Configuration.Provider {

    @Inject lateinit var emiReminderScheduler: EmiReminderScheduler
    @Inject lateinit var autoBackupScheduler: AutoBackupScheduler
    @Inject lateinit var appLockController: AppLockController
    @Inject lateinit var categoryTaxonomyMigration: CategoryTaxonomyMigration
    @Inject lateinit var hiltWorkerFactory: HiltWorkerFactory

    // AutoBackupWorker needs real Hilt injection (repository + file I/O at a scheduled
    // wall-clock time, unlike EmiReminderWorker's dependency-free design) — this Worker
    // factory is what makes @HiltWorker-annotated Workers instantiable. Falls back to
    // WorkManager's default reflection factory for any Worker not annotated @HiltWorker,
    // so EmiReminderWorker needs no changes.
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(hiltWorkerFactory).build()

    override fun onCreate() {
        super.onCreate()
        NotificationChannels.ensureCreated(this)
        emiReminderScheduler.start()
        autoBackupScheduler.start()
        CoroutineScope(Dispatchers.IO).launch { categoryTaxonomyMigration.run() }
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                emiReminderScheduler.rebuildNow()
                autoBackupScheduler.rebuildNow()
            }

            override fun onStop(owner: LifecycleOwner) {
                appLockController.markLocked()
            }
        })
    }
}
