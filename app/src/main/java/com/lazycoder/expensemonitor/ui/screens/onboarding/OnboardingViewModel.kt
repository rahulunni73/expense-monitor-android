package com.lazycoder.expensemonitor.ui.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lazycoder.expensemonitor.data.preferences.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Resolved once at the Compose root via hiltViewModel(), same shape AppLockViewModel/
 * AppThemeViewModel already use for app-wide (not per-screen) state. */
@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    // initialValue = true mirrors AppLockViewModel.shouldShowLockScreen's own defensive
    // default: assume the more-restrictive screen until the real preference loads, so a
    // returning user sees at most a brief flash covered by the splash hold, never the
    // reverse (a first-time user briefly seeing raw Main Tabs).
    val shouldShowOnboarding: StateFlow<Boolean> = userPreferencesRepository.hasSeenOnboarding
        .map { !it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    fun onOnboardingFinished() {
        viewModelScope.launch {
            userPreferencesRepository.setHasSeenOnboarding(true)
        }
    }
}
