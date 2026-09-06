package com.lazycoder.expensemonitor.ui.screens.profile

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lazycoder.expensemonitor.data.preferences.UserPreferencesRepository
import com.lazycoder.expensemonitor.profile.ProfilePhotoStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val displayName: String? = null,
    val photo: Bitmap? = null,
    val hasBudgetPlan: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val profilePhotoStorage: ProfilePhotoStorage
) : ViewModel() {

    // Bumped after every savePhoto() — the photo lives in a plain file, not a Flow, so
    // this forces the combine below to re-read it from disk.
    private val _photoRefreshTrigger = MutableStateFlow(0)

    val uiState: StateFlow<ProfileUiState> = combine(
        userPreferencesRepository.displayName,
        userPreferencesRepository.budgetPeriod,
        _photoRefreshTrigger
    ) { displayName, budgetPeriod, _ ->
        ProfileUiState(
            displayName = displayName,
            photo = profilePhotoStorage.loadPhoto(),
            hasBudgetPlan = budgetPeriod != null
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    fun saveDisplayName(name: String) {
        viewModelScope.launch { userPreferencesRepository.setDisplayName(name) }
    }

    fun savePhoto(bitmap: Bitmap) {
        viewModelScope.launch {
            profilePhotoStorage.savePhoto(bitmap)
            _photoRefreshTrigger.value++
        }
    }

    fun removePhoto() {
        viewModelScope.launch {
            profilePhotoStorage.deletePhoto()
            _photoRefreshTrigger.value++
        }
    }
}
