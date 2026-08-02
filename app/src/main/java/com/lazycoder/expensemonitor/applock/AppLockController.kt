package com.lazycoder.expensemonitor.applock

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Process-lifetime re-lock state — deliberately in-memory, not persisted. Starts
 * `true` (fail-locked) so the very first frame after a cold start with App Lock already
 * enabled never briefly reveals unlocked content before the real preference loads. */
@Singleton
class AppLockController @Inject constructor() {
    private val _isLocked = MutableStateFlow(true)
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    fun markLocked() {
        _isLocked.value = true
    }

    fun markUnlocked() {
        _isLocked.value = false
    }
}
