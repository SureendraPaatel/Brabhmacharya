package com.security.encryption

import android.content.Context
import androidx.core.content.edit
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class DatabasePassphraseProvider @Inject constructor(
    @ApplicationContext private val context: Context
) {

    fun getPassphrase(): ByteArray {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        val encryptedPrefs = EncryptedSharedPreferences.create(
            context,
            "secure_db_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )

        val existing = encryptedPrefs.getString("db_passphrase", null)
        if (existing != null) return existing.toByteArray(Charsets.UTF_8)

        val newPassphrase = generateSecurePassphrase()
        encryptedPrefs.edit { putString("db_passphrase", newPassphrase) }
        return newPassphrase.toByteArray(Charsets.UTF_8)
    }

    private fun generateSecurePassphrase(): String {
        val charset = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        val random = java.security.SecureRandom()
        return (0 until 32)
            .map { charset[random.nextInt(charset.length)] }
            .joinToString("")
    }
}