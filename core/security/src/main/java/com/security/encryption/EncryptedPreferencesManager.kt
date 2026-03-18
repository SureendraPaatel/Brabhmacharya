package com.security.encryption
import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EncryptedPreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private val masterKey: MasterKey by lazy {
        MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
    }
    
    private val encryptedPreferences: SharedPreferences by lazy {
        EncryptedSharedPreferences.create(
            context,
            "secure_preferences",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }
    
    // ========================================================================
    // PIN CODE MANAGEMENT
    // ========================================================================
    
    fun savePinCode(pinCode: String) {
        val hashedPin = hashPinCode(pinCode)
        encryptedPreferences.edit()
            .putString(KEY_PIN_CODE, hashedPin)
            .apply()
    }
    
    fun verifyPinCode(pinCode: String): Boolean {
        val savedHash = encryptedPreferences.getString(KEY_PIN_CODE, null) ?: return false
        val inputHash = hashPinCode(pinCode)
        return savedHash == inputHash
    }
    
    fun hasPinCode(): Boolean {
        return encryptedPreferences.contains(KEY_PIN_CODE)
    }
    
    fun removePinCode() {
        encryptedPreferences.edit()
            .remove(KEY_PIN_CODE)
            .apply()
    }
    
    private fun hashPinCode(pinCode: String): String {
        // Simple hash for PIN (in production, use proper hashing like BCrypt)
        return pinCode.hashCode().toString()
    }
    
    // ========================================================================
    // SECURE DATA STORAGE
    // ========================================================================
    
    fun saveSecureString(key: String, value: String) {
        encryptedPreferences.edit()
            .putString(key, value)
            .apply()
    }
    
    fun getSecureString(key: String, defaultValue: String? = null): String? {
        return encryptedPreferences.getString(key, defaultValue)
    }
    
    fun saveSecureInt(key: String, value: Int) {
        encryptedPreferences.edit()
            .putInt(key, value)
            .apply()
    }
    
    fun getSecureInt(key: String, defaultValue: Int = 0): Int {
        return encryptedPreferences.getInt(key, defaultValue)
    }
    
    fun saveSecureBoolean(key: String, value: Boolean) {
        encryptedPreferences.edit()
            .putBoolean(key, value)
            .apply()
    }
    
    fun getSecureBoolean(key: String, defaultValue: Boolean = false): Boolean {
        return encryptedPreferences.getBoolean(key, defaultValue)
    }
    
    fun saveSecureLong(key: String, value: Long) {
        encryptedPreferences.edit()
            .putLong(key, value)
            .apply()
    }
    
    fun getSecureLong(key: String, defaultValue: Long = 0L): Long {
        return encryptedPreferences.getLong(key, defaultValue)
    }
    
    fun removeSecureData(key: String) {
        encryptedPreferences.edit()
            .remove(key)
            .apply()
    }
    
    fun clearAllSecureData() {
        encryptedPreferences.edit()
            .clear()
            .apply()
    }
    
    companion object {
        private const val KEY_PIN_CODE = "pin_code"
    }
}