package com.lazycoder.expensemonitor.applock

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

private const val PREFS_FILE_NAME = "app_lock_secure_prefs"
private const val KEY_PIN = "pin"

/** PIN is stored as plain text inside EncryptedSharedPreferences (Android Keystore-backed
 * AES encryption at rest) per spec §5.2 — deliberately not hashed, since it needs to be
 * directly comparable and there's no server-side brute-force concern for a local secret. */
@Singleton
class PinStorage @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs: SharedPreferences = run {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            PREFS_FILE_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun hasPin(): Boolean = prefs.contains(KEY_PIN)

    fun savePin(pin: String) {
        prefs.edit { putString(KEY_PIN, pin) }
    }

    fun verifyPin(pin: String): Boolean = prefs.getString(KEY_PIN, null) == pin
}
