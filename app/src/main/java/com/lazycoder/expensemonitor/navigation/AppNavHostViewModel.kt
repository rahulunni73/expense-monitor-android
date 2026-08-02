package com.lazycoder.expensemonitor.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lazycoder.expensemonitor.data.preferences.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AppNavHostViewModel @Inject constructor(
    userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {
    val debtsTabEnabled: StateFlow<Boolean> = userPreferencesRepository.debtsTabEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)
}