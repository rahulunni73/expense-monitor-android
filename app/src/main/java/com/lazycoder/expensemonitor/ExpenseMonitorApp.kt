package com.lazycoder.expensemonitor

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.lazycoder.expensemonitor.applock.AppLockController
import com.lazycoder.expensemonitor.data.CategoryTaxonomyMigration
import com.lazycoder.expensemonitor.notifications.EmiReminderScheduler
import com.lazycoder.expensemonitor.notifications.NotificationChannels
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@HiltAndroidApp
class ExpenseMonitorApp : Application() {

    @Inject lateinit var emiReminderScheduler: EmiReminderScheduler
    @Inject lateinit var appLockController: AppLockController
    @Inject lateinit var categoryTaxonomyMigration: CategoryTaxonomyMigration

    override fun onCreate() {
        super.onCreate()
        NotificationChannels.ensureCreated(this)
        emiReminderScheduler.start()
        CoroutineScope(Dispatchers.IO).launch { categoryTaxonomyMigration.run() }
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                emiReminderScheduler.rebuildNow()
            }

            override fun onStop(owner: LifecycleOwner) {
                appLockController.markLocked()
            }
        })
    }
}
