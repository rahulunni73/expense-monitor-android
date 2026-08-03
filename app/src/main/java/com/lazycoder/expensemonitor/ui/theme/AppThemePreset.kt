package com.lazycoder.expensemonitor.ui.theme

/** A "Special" preset existed briefly in iOS history and was removed — don't build it. */
enum class AppThemePreset(val id: String) {
    MIDNIGHT("midnight"),
    NOIR("noir"),
    DUSK("dusk"),
    SLATE("slate"),
    SAGE("sage"),
    LAGOON("lagoon"),
    ONYX("onyx");

    companion object {
        /** Falls back to MIDNIGHT if a stored ID doesn't match any known preset — matters
         * if a future version ever removes a preset, exactly like "Special" was removed
         * without needing a migration. */
        fun fromId(id: String?): AppThemePreset = entries.firstOrNull { it.id == id } ?: MIDNIGHT
    }
}
