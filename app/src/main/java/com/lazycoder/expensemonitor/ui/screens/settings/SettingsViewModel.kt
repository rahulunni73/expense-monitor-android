package com.lazycoder.expensemonitor.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lazycoder.expensemonitor.BuildConfig
import com.lazycoder.expensemonitor.applock.PinStorage
import com.lazycoder.expensemonitor.data.preferences.UserPreferencesRepository
import com.lazycoder.expensemonitor.ui.theme.AppThemePreset
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val themePreset: AppThemePreset = AppThemePreset.MIDNIGHT,
    val debtsTabEnabled: Boolean = true,
    val appLockEnabled: Boolean = false,
    val emiRemindersEnabled: Boolean = false,
    val loansEnabled: Boolean = true,
    val creditCardsEnabled: Boolean = true,
    val chitFundsEnabled: Boolean = true,
    val leadDays: Int = 1,
    val reminderHour: Int = 9,
    val reminderMinute: Int = 0,
    val appVersion: String = BuildConfig.VERSION_NAME,
    val homeCardNetBalanceEnabled: Boolean = true,
    val homeCardSpentTodayEnabled: Boolean = true,
    val homeCardEmiChitEnabled: Boolean = true,
    val homeCardDebtsEnabled: Boolean = true,
    val homeCardTodayVsAverageEnabled: Boolean = true,
    val homeCardTopCategoryEnabled: Boolean = true,
    val homeCardUpcomingDueEnabled: Boolean = true,
    val homeCardBudgetPaceEnabled: Boolean = true
)

private data class ThemeAndToggles(
    val theme: AppThemePreset,
    val debtsTabEnabled: Boolean,
    val appLockEnabled: Boolean
)

private data class ReminderToggles(val enabled: Boolean, val loans: Boolean, val creditCards: Boolean, val chitFunds: Boolean)

private data class ReminderSchedule(val leadDays: Int, val hour: Int, val minute: Int)

private data class HomeCardTogglesA(val netBalance: Boolean, val spentToday: Boolean, val emiChit: Boolean, val debts: Boolean)

private data class HomeCardTogglesB(
    val todayVsAverage: Boolean,
    val topCategory: Boolean,
    val upcomingDue: Boolean,
    val budgetPace: Boolean
)

private data class HomeCardToggles(val a: HomeCardTogglesA, val b: HomeCardTogglesB)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val pinStorage: PinStorage
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        combine(
            userPreferencesRepository.themePreset,
            userPreferencesRepository.debtsTabEnabled,
            userPreferencesRepository.appLockEnabled,
            ::ThemeAndToggles
        ),
        combine(
            userPreferencesRepository.emiRemindersEnabled,
            userPreferencesRepository.emiRemindersLoansEnabled,
            userPreferencesRepository.emiRemindersCreditCardsEnabled,
            userPreferencesRepository.emiRemindersChitFundsEnabled,
            ::ReminderToggles
        ),
        combine(
            userPreferencesRepository.emiRemindersLeadDays,
            userPreferencesRepository.emiRemindersTimeHour,
            userPreferencesRepository.emiRemindersTimeMinute,
            ::ReminderSchedule
        ),
        combine(
            combine(
                userPreferencesRepository.homeCardNetBalanceEnabled,
                userPreferencesRepository.homeCardSpentTodayEnabled,
                userPreferencesRepository.homeCardEmiChitEnabled,
                userPreferencesRepository.homeCardDebtsEnabled,
                ::HomeCardTogglesA
            ),
            combine(
                userPreferencesRepository.homeCardTodayVsAverageEnabled,
                userPreferencesRepository.homeCardTopCategoryEnabled,
                userPreferencesRepository.homeCardUpcomingDueEnabled,
                userPreferencesRepository.homeCardBudgetPaceEnabled,
                ::HomeCardTogglesB
            ),
            ::HomeCardToggles
        )
    ) { themeAndToggles, toggles, schedule, homeCards ->
        SettingsUiState(
            themePreset = themeAndToggles.theme,
            debtsTabEnabled = themeAndToggles.debtsTabEnabled,
            appLockEnabled = themeAndToggles.appLockEnabled,
            emiRemindersEnabled = toggles.enabled,
            loansEnabled = toggles.loans,
            creditCardsEnabled = toggles.creditCards,
            chitFundsEnabled = toggles.chitFunds,
            leadDays = schedule.leadDays,
            reminderHour = schedule.hour,
            reminderMinute = schedule.minute,
            homeCardNetBalanceEnabled = homeCards.a.netBalance,
            homeCardSpentTodayEnabled = homeCards.a.spentToday,
            homeCardEmiChitEnabled = homeCards.a.emiChit,
            homeCardDebtsEnabled = homeCards.a.debts,
            homeCardTodayVsAverageEnabled = homeCards.b.todayVsAverage,
            homeCardTopCategoryEnabled = homeCards.b.topCategory,
            homeCardUpcomingDueEnabled = homeCards.b.upcomingDue,
            homeCardBudgetPaceEnabled = homeCards.b.budgetPace
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    /** Spec's "auto-corrects back to off next time this screen appears" rule — called
     * from a LaunchedEffect(Unit) on screen entry with a freshly-checked permission
     * state, mirroring TransactionsViewModel.onSearchScreenEntered()'s seed-on-entry
     * pattern. */
    fun onScreenEntered(notificationPermissionGranted: Boolean) {
        if (!notificationPermissionGranted && uiState.value.emiRemindersEnabled) {
            setEmiRemindersEnabled(false)
        }
    }

    fun onThemeSelected(preset: AppThemePreset) {
        viewModelScope.launch { userPreferencesRepository.setThemePreset(preset) }
    }

    fun onDebtsTabToggled(enabled: Boolean) {
        viewModelScope.launch { userPreferencesRepository.setDebtsTabEnabled(enabled) }
    }

    fun hasExistingPin(): Boolean = pinStorage.hasPin()

    fun enableAppLock() {
        viewModelScope.launch { userPreferencesRepository.setAppLockEnabled(true) }
    }

    fun disableAppLock() {
        viewModelScope.launch { userPreferencesRepository.setAppLockEnabled(false) }
    }

    fun setEmiRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch { userPreferencesRepository.setEmiRemindersEnabled(enabled) }
    }

    fun onLoansReminderToggled(enabled: Boolean) {
        viewModelScope.launch { userPreferencesRepository.setEmiRemindersLoansEnabled(enabled) }
    }

    fun onCreditCardsReminderToggled(enabled: Boolean) {
        viewModelScope.launch { userPreferencesRepository.setEmiRemindersCreditCardsEnabled(enabled) }
    }

    fun onChitFundsReminderToggled(enabled: Boolean) {
        viewModelScope.launch { userPreferencesRepository.setEmiRemindersChitFundsEnabled(enabled) }
    }

    fun onLeadDaysSelected(days: Int) {
        viewModelScope.launch { userPreferencesRepository.setEmiRemindersLeadDays(days) }
    }

    fun onReminderTimeSelected(hour: Int, minute: Int) {
        viewModelScope.launch { userPreferencesRepository.setEmiRemindersTime(hour, minute) }
    }

    fun onHomeCardNetBalanceToggled(enabled: Boolean) {
        viewModelScope.launch { userPreferencesRepository.setHomeCardNetBalanceEnabled(enabled) }
    }

    fun onHomeCardSpentTodayToggled(enabled: Boolean) {
        viewModelScope.launch { userPreferencesRepository.setHomeCardSpentTodayEnabled(enabled) }
    }

    fun onHomeCardEmiChitToggled(enabled: Boolean) {
        viewModelScope.launch { userPreferencesRepository.setHomeCardEmiChitEnabled(enabled) }
    }

    fun onHomeCardDebtsToggled(enabled: Boolean) {
        viewModelScope.launch { userPreferencesRepository.setHomeCardDebtsEnabled(enabled) }
    }

    fun onHomeCardTodayVsAverageToggled(enabled: Boolean) {
        viewModelScope.launch { userPreferencesRepository.setHomeCardTodayVsAverageEnabled(enabled) }
    }

    fun onHomeCardTopCategoryToggled(enabled: Boolean) {
        viewModelScope.launch { userPreferencesRepository.setHomeCardTopCategoryEnabled(enabled) }
    }

    fun onHomeCardUpcomingDueToggled(enabled: Boolean) {
        viewModelScope.launch { userPreferencesRepository.setHomeCardUpcomingDueEnabled(enabled) }
    }

    fun onHomeCardBudgetPaceToggled(enabled: Boolean) {
        viewModelScope.launch { userPreferencesRepository.setHomeCardBudgetPaceEnabled(enabled) }
    }
}
