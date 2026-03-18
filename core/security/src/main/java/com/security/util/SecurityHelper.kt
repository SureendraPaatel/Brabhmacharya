package com.security.util
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

object SecurityHelper {
    
    private const val ALGORITHM = "AES/CBC/PKCS5Padding"
    private const val KEY_SIZE = 256
    
    /**
     * Generate a secure random string
     */
    fun generateSecureRandomString(length: Int = 32): String {
        val charset = ('a'..'z') + ('A'..'Z') + ('0'..'9')
        val random = SecureRandom()
        return (1..length)
            .map { charset[random.nextInt(charset.size)] }
            .joinToString("")
    }
    
    /**
     * Hash a string using SHA-256
     */
    fun hashSHA256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
    
    /**
     * Generate AES key
     */
    fun generateAESKey(): SecretKey {
        val keyGenerator = KeyGenerator.getInstance("AES")
        keyGenerator.init(KEY_SIZE, SecureRandom())
        return keyGenerator.generateKey()
    }
    
    /**
     * Encrypt data with AES
     */
    fun encryptAES(data: String, key: SecretKey): String {
        val cipher = Cipher.getInstance(ALGORITHM)
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val iv = cipher.iv
        val encrypted = cipher.doFinal(data.toByteArray())
        
        // Combine IV and encrypted data
        val combined = iv + encrypted
        return Base64.encodeToString(combined, Base64.DEFAULT)
    }
    
    /**
     * Decrypt data with AES
     */
    fun decryptAES(encryptedData: String, key: SecretKey): String {
        val combined = Base64.decode(encryptedData, Base64.DEFAULT)
        
        // Extract IV and encrypted data
        val iv = combined.copyOfRange(0, 16)
        val encrypted = combined.copyOfRange(16, combined.size)
        
        val cipher = Cipher.getInstance(ALGORITHM)
        val ivSpec = IvParameterSpec(iv)
        cipher.init(Cipher.DECRYPT_MODE, key, ivSpec)
        
        val decrypted = cipher.doFinal(encrypted)
        return String(decrypted)
    }
    
    /**
     * Validate PIN format
     */
    fun isValidPin(pin: String): Boolean {
        return pin.length in 4..6 && pin.all { it.isDigit() }
    }
    
    /**
     * Generate random PIN
     */
    fun generateRandomPin(length: Int = 4): String {
        val random = SecureRandom()
        return (1..length)
            .map { random.nextInt(10) }
            .joinToString("")
    }
    
    /**
     * Obfuscate string (for display)
     */
    fun obfuscateString(input: String, visibleChars: Int = 4): String {
        if (input.length <= visibleChars) {
            return "*".repeat(input.length)
        }
        val visible = input.takeLast(visibleChars)
        val hidden = "*".repeat(input.length - visibleChars)
        return hidden + visible
    }
}