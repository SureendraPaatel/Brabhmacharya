package com.security.applock

import com.security.encryption.EncryptedPreferencesManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppLockManager @Inject constructor(
    private val encryptedPreferences: EncryptedPreferencesManager
) {
    
    private val _isLocked = MutableStateFlow(false)
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()
    
    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()
    
    private var lastActiveTime: Long = 0L
    private var autoLockTimeout: Long = 5 * 60 * 1000L // 5 minutes default
    
    init {
        // Initialize lock state
        _isLocked.value = shouldLockApp()
    }
    
    // ========================================================================
    // LOCK STATE MANAGEMENT
    // ========================================================================
    
    fun lockApp() {
        _isLocked.value = true
        _isUnlocked.value = false
    }
    
    fun unlockApp() {
        _isLocked.value = false
        _isUnlocked.value = true
        lastActiveTime = System.currentTimeMillis()
    }
    
    fun updateLastActiveTime() {
        lastActiveTime = System.currentTimeMillis()
    }
    
    fun shouldLockApp(): Boolean {
        if (!isAppLockEnabled()) {
            return false
        }
        
        if (lastActiveTime == 0L) {
            return true // First launch
        }
        
        val timeSinceActive = System.currentTimeMillis() - lastActiveTime
        return timeSinceActive > autoLockTimeout
    }
    
    fun setAutoLockTimeout(minutes: Int) {
        autoLockTimeout = minutes * 60 * 1000L
    }
    
    // ========================================================================
    // APP LOCK CONFIGURATION
    // ========================================================================
    
    fun isAppLockEnabled(): Boolean {
        return encryptedPreferences.getSecureBoolean("app_lock_enabled", false)
    }
    
    fun enableAppLock(pinCode: String) {
        encryptedPreferences.savePinCode(pinCode)
        encryptedPreferences.saveSecureBoolean("app_lock_enabled", true)
        lockApp()
    }
    
    fun disableAppLock() {
        encryptedPreferences.saveSecureBoolean("app_lock_enabled", false)
        encryptedPreferences.removePinCode()
        unlockApp()
    }
    
    fun verifyPin(pinCode: String): Boolean {
        return encryptedPreferences.verifyPinCode(pinCode)
    }
    
    fun changePinCode(oldPin: String, newPin: String): Boolean {
        if (verifyPin(oldPin)) {
            encryptedPreferences.savePinCode(newPin)
            return true
        }
        return false
    }
    
    fun hasPinCode(): Boolean {
        return encryptedPreferences.hasPinCode()
    }
    
    // ========================================================================
    // BIOMETRIC CONFIGURATION
    // ========================================================================
    
    fun isBiometricEnabled(): Boolean {
        return encryptedPreferences.getSecureBoolean("biometric_enabled", false)
    }
    
    fun setBiometricEnabled(enabled: Boolean) {
        encryptedPreferences.saveSecureBoolean("biometric_enabled", enabled)
    }
}