package com.lazycoder.expensemonitor.applock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lazycoder.expensemonitor.data.preferences.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Resolved once at the Compose root via hiltViewModel(), same shape AppThemeViewModel
 * already uses for app-wide (not per-screen) state. */
@HiltViewModel
class AppLockViewModel @Inject constructor(
    userPreferencesRepository: UserPreferencesRepository,
    appLockController: AppLockController
) : ViewModel() {
    val shouldShowLockScreen: StateFlow<Boolean> = combine(
        userPreferencesRepository.appLockEnabled,
        appLockController.isLocked
    ) { enabled, locked -> enabled && locked }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)
}
