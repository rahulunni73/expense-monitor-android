package com.lazycoder.expensemonitor.ui.screens.applock

import androidx.lifecycle.ViewModel
import com.lazycoder.expensemonitor.applock.AppLockController
import com.lazycoder.expensemonitor.applock.PinStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LockScreenViewModel @Inject constructor(
    private val pinStorage: PinStorage,
    private val appLockController: AppLockController
) : ViewModel() {

    /** Compares the typed 4 digits directly against the stored PIN — no lockout/
     * attempt-limit logic per spec, unlimited retries. */
    fun verifyPin(pin: String): Boolean {
        val correct = pinStorage.verifyPin(pin)
        if (correct) appLockController.markUnlocked()
        return correct
    }

    fun markUnlocked() {
        appLockController.markUnlocked()
    }
}
