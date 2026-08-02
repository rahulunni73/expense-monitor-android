package com.lazycoder.expensemonitor.ui.screens.applock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lazycoder.expensemonitor.applock.PinStorage
import com.lazycoder.expensemonitor.data.preferences.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class PinSetupViewModel @Inject constructor(
    private val pinStorage: PinStorage,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    /** Saves the PIN first, then flips the preference on — never the reverse order,
     * matching spec's "never flip the enabled flag without a real PIN behind it." */
    fun savePinAndEnable(pin: String, onDone: () -> Unit) {
        viewModelScope.launch {
            pinStorage.savePin(pin)
            userPreferencesRepository.setAppLockEnabled(true)
            onDone()
        }
    }
}
