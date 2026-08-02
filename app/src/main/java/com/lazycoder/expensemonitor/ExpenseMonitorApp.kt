package com.lazycoder.expensemonitor

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.lazycoder.expensemonitor.applock.AppLockController
import com.lazycoder.expensemonitor.notifications.EmiReminderScheduler
import com.lazycoder.expensemonitor.notifications.NotificationChannels
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class ExpenseMonitorApp : Application() {

    @Inject lateinit var emiReminderScheduler: EmiReminderScheduler
    @Inject lateinit var appLockController: AppLockController

    override fun onCreate() {
        super.onCreate()
        NotificationChannels.ensureCreated(this)
        emiReminderScheduler.start()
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
