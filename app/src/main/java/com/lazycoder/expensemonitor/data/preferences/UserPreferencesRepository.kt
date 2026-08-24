package com.lazycoder.expensemonitor.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.lazycoder.expensemonitor.domain.BackupFrequency
import com.lazycoder.expensemonitor.domain.BudgetPeriod
import com.lazycoder.expensemonitor.ui.theme.AppThemePreset
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserPreferencesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    val hasSeenOnboarding: Flow<Boolean> =
        dataStore.data.map { it[PreferenceKeys.HAS_SEEN_ONBOARDING] ?: false }

    // Defaults to true — Phase 7 added the real Settings Switch for this, so the user can
    // always turn it off in one tap; kept on by default rather than reverting to spec's
    // literal false, since active Debts data already exists from Phase 6 testing.
    val debtsTabEnabled: Flow<Boolean> =
        dataStore.data.map { it[PreferenceKeys.DEBTS_TAB_ENABLED] ?: true }

    val themePreset: Flow<AppThemePreset> =
        dataStore.data.map { AppThemePreset.fromId(it[PreferenceKeys.THEME_ID]) }

    // Off by default per spec §5.2. Never included in Backup & Restore (Phase 9) — a
    // restored backup must never be able to set this true with no PIN behind it.
    val appLockEnabled: Flow<Boolean> =
        dataStore.data.map { it[PreferenceKeys.APP_LOCK_ENABLED] ?: false }

    val emiRemindersEnabled: Flow<Boolean> =
        dataStore.data.map { it[PreferenceKeys.EMI_REMINDERS_ENABLED] ?: false }

    val emiRemindersLoansEnabled: Flow<Boolean> =
        dataStore.data.map { it[PreferenceKeys.EMI_REMINDERS_LOANS_ENABLED] ?: true }

    val emiRemindersCreditCardsEnabled: Flow<Boolean> =
        dataStore.data.map { it[PreferenceKeys.EMI_REMINDERS_CREDIT_CARDS_ENABLED] ?: true }

    val emiRemindersChitFundsEnabled: Flow<Boolean> =
        dataStore.data.map { it[PreferenceKeys.EMI_REMINDERS_CHIT_FUNDS_ENABLED] ?: true }

    val emiRemindersLeadDays: Flow<Int> =
        dataStore.data.map { it[PreferenceKeys.EMI_REMINDERS_LEAD_DAYS] ?: 1 }

    val emiRemindersTimeHour: Flow<Int> =
        dataStore.data.map { it[PreferenceKeys.EMI_REMINDERS_TIME_HOUR] ?: 9 }

    val emiRemindersTimeMinute: Flow<Int> =
        dataStore.data.map { it[PreferenceKeys.EMI_REMINDERS_TIME_MINUTE] ?: 0 }

    val displayName: Flow<String?> =
        dataStore.data.map { it[PreferenceKeys.DISPLAY_NAME] }

    // Absence means "no budget plan exists yet" — drives Profile's Budget Plan tile
    // smart-routing (wizard vs. progress) and Reports' Budget Plan teaser.
    val budgetPeriod: Flow<BudgetPeriod?> =
        dataStore.data.map { BudgetPeriod.fromId(it[PreferenceKeys.BUDGET_PERIOD]) }

    val hasMigratedCategoryTaxonomyV1: Flow<Boolean> =
        dataStore.data.map { it[PreferenceKeys.HAS_MIGRATED_CATEGORY_TAXONOMY_V1] ?: false }

    val hasRemovedStaffSalariesCategoryV1: Flow<Boolean> =
        dataStore.data.map { it[PreferenceKeys.HAS_REMOVED_STAFF_SALARIES_CATEGORY_V1] ?: false }

    // All default true — every Home card (existing and newly suggested) starts visible so
    // the user sees what's available before deciding to hide any of them in Settings.
    val homeCardNetBalanceEnabled: Flow<Boolean> =
        dataStore.data.map { it[PreferenceKeys.HOME_CARD_NET_BALANCE_ENABLED] ?: true }

    val homeCardSpentTodayEnabled: Flow<Boolean> =
        dataStore.data.map { it[PreferenceKeys.HOME_CARD_SPENT_TODAY_ENABLED] ?: true }

    val homeCardEmiChitEnabled: Flow<Boolean> =
        dataStore.data.map { it[PreferenceKeys.HOME_CARD_EMI_CHIT_ENABLED] ?: true }

    val homeCardDebtsEnabled: Flow<Boolean> =
        dataStore.data.map { it[PreferenceKeys.HOME_CARD_DEBTS_ENABLED] ?: true }

    val homeCardTodayVsAverageEnabled: Flow<Boolean> =
        dataStore.data.map { it[PreferenceKeys.HOME_CARD_TODAY_VS_AVERAGE_ENABLED] ?: true }

    val homeCardTopCategoryEnabled: Flow<Boolean> =
        dataStore.data.map { it[PreferenceKeys.HOME_CARD_TOP_CATEGORY_ENABLED] ?: true }

    val homeCardUpcomingDueEnabled: Flow<Boolean> =
        dataStore.data.map { it[PreferenceKeys.HOME_CARD_UPCOMING_DUE_ENABLED] ?: true }

    val homeCardBudgetPaceEnabled: Flow<Boolean> =
        dataStore.data.map { it[PreferenceKeys.HOME_CARD_BUDGET_PACE_ENABLED] ?: true }

    val autoBackupEnabled: Flow<Boolean> =
        dataStore.data.map { it[PreferenceKeys.AUTO_BACKUP_ENABLED] ?: false }

    val autoBackupFrequency: Flow<BackupFrequency> =
        dataStore.data.map { BackupFrequency.fromId(it[PreferenceKeys.AUTO_BACKUP_FREQUENCY]) }

    // Off-peak default, deliberately distinct from EMI reminders' 9:00 default.
    val autoBackupTimeHour: Flow<Int> =
        dataStore.data.map { it[PreferenceKeys.AUTO_BACKUP_TIME_HOUR] ?: 2 }

    val autoBackupTimeMinute: Flow<Int> =
        dataStore.data.map { it[PreferenceKeys.AUTO_BACKUP_TIME_MINUTE] ?: 0 }

    val autoBackupFolderUri: Flow<String?> =
        dataStore.data.map { it[PreferenceKeys.AUTO_BACKUP_FOLDER_URI] }

    val autoBackupLastSuccessAt: Flow<Long?> =
        dataStore.data.map { it[PreferenceKeys.AUTO_BACKUP_LAST_SUCCESS_AT] }

    suspend fun setHasSeenOnboarding(value: Boolean) {
        dataStore.edit { it[PreferenceKeys.HAS_SEEN_ONBOARDING] = value }
    }

    suspend fun setDebtsTabEnabled(value: Boolean) {
        dataStore.edit { it[PreferenceKeys.DEBTS_TAB_ENABLED] = value }
    }

    suspend fun setThemePreset(preset: AppThemePreset) {
        dataStore.edit { it[PreferenceKeys.THEME_ID] = preset.id }
    }

    suspend fun setAppLockEnabled(value: Boolean) {
        dataStore.edit { it[PreferenceKeys.APP_LOCK_ENABLED] = value }
    }

    suspend fun setEmiRemindersEnabled(value: Boolean) {
        dataStore.edit { it[PreferenceKeys.EMI_REMINDERS_ENABLED] = value }
    }

    suspend fun setEmiRemindersLoansEnabled(value: Boolean) {
        dataStore.edit { it[PreferenceKeys.EMI_REMINDERS_LOANS_ENABLED] = value }
    }

    suspend fun setEmiRemindersCreditCardsEnabled(value: Boolean) {
        dataStore.edit { it[PreferenceKeys.EMI_REMINDERS_CREDIT_CARDS_ENABLED] = value }
    }

    suspend fun setEmiRemindersChitFundsEnabled(value: Boolean) {
        dataStore.edit { it[PreferenceKeys.EMI_REMINDERS_CHIT_FUNDS_ENABLED] = value }
    }

    suspend fun setEmiRemindersLeadDays(value: Int) {
        dataStore.edit { it[PreferenceKeys.EMI_REMINDERS_LEAD_DAYS] = value }
    }

    suspend fun setEmiRemindersTime(hour: Int, minute: Int) {
        dataStore.edit {
            it[PreferenceKeys.EMI_REMINDERS_TIME_HOUR] = hour
            it[PreferenceKeys.EMI_REMINDERS_TIME_MINUTE] = minute
        }
    }

    suspend fun setDisplayName(name: String?) {
        dataStore.edit {
            if (name.isNullOrBlank()) it.remove(PreferenceKeys.DISPLAY_NAME) else it[PreferenceKeys.DISPLAY_NAME] = name
        }
    }

    suspend fun setBudgetPeriod(period: BudgetPeriod) {
        dataStore.edit { it[PreferenceKeys.BUDGET_PERIOD] = period.name }
    }

    suspend fun setHasMigratedCategoryTaxonomyV1(value: Boolean) {
        dataStore.edit { it[PreferenceKeys.HAS_MIGRATED_CATEGORY_TAXONOMY_V1] = value }
    }

    suspend fun setHasRemovedStaffSalariesCategoryV1(value: Boolean) {
        dataStore.edit { it[PreferenceKeys.HAS_REMOVED_STAFF_SALARIES_CATEGORY_V1] = value }
    }

    suspend fun setHomeCardNetBalanceEnabled(value: Boolean) {
        dataStore.edit { it[PreferenceKeys.HOME_CARD_NET_BALANCE_ENABLED] = value }
    }

    suspend fun setHomeCardSpentTodayEnabled(value: Boolean) {
        dataStore.edit { it[PreferenceKeys.HOME_CARD_SPENT_TODAY_ENABLED] = value }
    }

    suspend fun setHomeCardEmiChitEnabled(value: Boolean) {
        dataStore.edit { it[PreferenceKeys.HOME_CARD_EMI_CHIT_ENABLED] = value }
    }

    suspend fun setHomeCardDebtsEnabled(value: Boolean) {
        dataStore.edit { it[PreferenceKeys.HOME_CARD_DEBTS_ENABLED] = value }
    }

    suspend fun setHomeCardTodayVsAverageEnabled(value: Boolean) {
        dataStore.edit { it[PreferenceKeys.HOME_CARD_TODAY_VS_AVERAGE_ENABLED] = value }
    }

    suspend fun setHomeCardTopCategoryEnabled(value: Boolean) {
        dataStore.edit { it[PreferenceKeys.HOME_CARD_TOP_CATEGORY_ENABLED] = value }
    }

    suspend fun setHomeCardUpcomingDueEnabled(value: Boolean) {
        dataStore.edit { it[PreferenceKeys.HOME_CARD_UPCOMING_DUE_ENABLED] = value }
    }

    suspend fun setHomeCardBudgetPaceEnabled(value: Boolean) {
        dataStore.edit { it[PreferenceKeys.HOME_CARD_BUDGET_PACE_ENABLED] = value }
    }

    suspend fun setAutoBackupEnabled(value: Boolean) {
        dataStore.edit { it[PreferenceKeys.AUTO_BACKUP_ENABLED] = value }
    }

    suspend fun setAutoBackupFrequency(frequency: BackupFrequency) {
        dataStore.edit { it[PreferenceKeys.AUTO_BACKUP_FREQUENCY] = frequency.name }
    }

    suspend fun setAutoBackupTime(hour: Int, minute: Int) {
        dataStore.edit {
            it[PreferenceKeys.AUTO_BACKUP_TIME_HOUR] = hour
            it[PreferenceKeys.AUTO_BACKUP_TIME_MINUTE] = minute
        }
    }

    suspend fun setAutoBackupFolderUri(uri: String?) {
        dataStore.edit {
            if (uri == null) it.remove(PreferenceKeys.AUTO_BACKUP_FOLDER_URI) else it[PreferenceKeys.AUTO_BACKUP_FOLDER_URI] = uri
        }
    }

    suspend fun setAutoBackupLastSuccessAt(epochMillis: Long) {
        dataStore.edit { it[PreferenceKeys.AUTO_BACKUP_LAST_SUCCESS_AT] = epochMillis }
    }
}
