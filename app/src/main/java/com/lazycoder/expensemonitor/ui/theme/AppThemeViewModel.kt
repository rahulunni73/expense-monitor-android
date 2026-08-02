package com.lazycoder.expensemonitor.ui.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lazycoder.expensemonitor.data.preferences.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class AppThemeViewModel @Inject constructor(
    userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {
    val themePreset: StateFlow<AppThemePreset> = userPreferencesRepository.themePreset
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppThemePreset.MIDNIGHT)
}
