package com.lazycoder.expensemonitor.domain

/** How often automatic backups repeat. Persisted by name in DataStore, so renaming an
 * entry would silently reset anyone's saved choice back to the default — add new entries
 * rather than renaming existing ones. */
enum class BackupFrequency {
    DAILY,
    WEEKLY,
    MONTHLY;

    companion object {
        fun fromId(id: String?): BackupFrequency = entries.firstOrNull { it.name == id } ?: DAILY
    }
}
