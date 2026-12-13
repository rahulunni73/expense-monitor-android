package com.lazycoder.expensemonitor.data.preferences

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object PreferenceKeys {
    val HAS_SEEN_ONBOARDING = booleanPreferencesKey("has_seen_onboarding")
    val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
    val DEBTS_TAB_ENABLED = booleanPreferencesKey("debts_tab_enabled")
    val THEME_ID = stringPreferencesKey("theme_id")

    val EMI_REMINDERS_ENABLED = booleanPreferencesKey("emi_reminders_enabled")
    val EMI_REMINDERS_LOANS_ENABLED = booleanPreferencesKey("emi_reminders_loans_enabled")
    val EMI_REMINDERS_CREDIT_CARDS_ENABLED = booleanPreferencesKey("emi_reminders_credit_cards_enabled")
    val EMI_REMINDERS_CHIT_FUNDS_ENABLED = booleanPreferencesKey("emi_reminders_chit_funds_enabled")
    val EMI_REMINDERS_LEAD_DAYS = intPreferencesKey("emi_reminders_lead_days")
    val EMI_REMINDERS_TIME_HOUR = intPreferencesKey("emi_reminders_time_hour")
    val EMI_REMINDERS_TIME_MINUTE = intPreferencesKey("emi_reminders_time_minute")

    val DISPLAY_NAME = stringPreferencesKey("display_name")
    val BUDGET_PERIOD = stringPreferencesKey("budget_period")

    val HAS_MIGRATED_CATEGORY_TAXONOMY_V1 = booleanPreferencesKey("has_migrated_category_taxonomy_v1")
    val HAS_REMOVED_STAFF_SALARIES_CATEGORY_V1 = booleanPreferencesKey("has_removed_staff_salaries_category_v1")

    val HOME_AMOUNTS_HIDDEN = booleanPreferencesKey("home_amounts_hidden")
    val DASHBOARD_WIDGET = stringPreferencesKey("dashboard_widget")

    val AUTO_BACKUP_ENABLED = booleanPreferencesKey("auto_backup_enabled")
    val AUTO_BACKUP_FREQUENCY = stringPreferencesKey("auto_backup_frequency")
    val AUTO_BACKUP_TIME_HOUR = intPreferencesKey("auto_backup_time_hour")
    val AUTO_BACKUP_TIME_MINUTE = intPreferencesKey("auto_backup_time_minute")
    val AUTO_BACKUP_FOLDER_URI = stringPreferencesKey("auto_backup_folder_uri")
    val AUTO_BACKUP_LAST_SUCCESS_AT = longPreferencesKey("auto_backup_last_success_at")
}