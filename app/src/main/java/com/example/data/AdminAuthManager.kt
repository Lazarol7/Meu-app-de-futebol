package com.example.data

import android.content.Context
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Local salted SHA-256 secret password manager for the single Administrator mode.
 * No password is ever hardcoded in source code; on first admin setup the owner
 * defines their own secret password, and every app launch starts in Spectator Mode.
 */
class AdminAuthManager(context: Context) {
    private val prefs = runCatching {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }.getOrNull()

    fun hasPasswordConfigured(): Boolean {
        return try {
            val hash = prefs?.getString(KEY_HASH, null)
            val salt = prefs?.getString(KEY_SALT, null)
            !hash.isNullOrBlank() && !salt.isNullOrBlank()
        } catch (_: Throwable) {
            false
        }
    }

    fun setupInitialPassword(newPassword: String): Boolean {
        if (hasPasswordConfigured()) return false
        val trimmed = newPassword.trim()
        if (trimmed.length < MIN_PASSWORD_LENGTH) return false
        return saveSaltedHash(trimmed)
    }

    fun verifyPassword(candidate: String): Boolean {
        return try {
            val storedHashB64 = prefs?.getString(KEY_HASH, null) ?: return false
            val storedSaltB64 = prefs?.getString(KEY_SALT, null) ?: return false
            val storedHash = Base64.decode(storedHashB64, Base64.NO_WRAP)
            val salt = Base64.decode(storedSaltB64, Base64.NO_WRAP)
            val candidateHash = hashWithSalt(candidate.trim(), salt)
            MessageDigest.isEqual(storedHash, candidateHash)
        } catch (_: Throwable) {
            false
        }
    }

    fun changePassword(currentPassword: String, newPassword: String): Boolean {
        if (!verifyPassword(currentPassword)) return false
        val trimmed = newPassword.trim()
        if (trimmed.length < MIN_PASSWORD_LENGTH) return false
        return saveSaltedHash(trimmed)
    }

    private fun saveSaltedHash(password: String): Boolean {
        return try {
            val salt = ByteArray(16)
            SecureRandom().nextBytes(salt)
            val hash = hashWithSalt(password, salt)
            prefs?.edit()
                ?.putString(KEY_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
                ?.putString(KEY_HASH, Base64.encodeToString(hash, Base64.NO_WRAP))
                ?.apply()
            prefs != null
        } catch (_: Throwable) {
            false
        }
    }

    private fun hashWithSalt(password: String, salt: ByteArray): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(salt)
        digest.update(password.toByteArray(Charsets.UTF_8))
        return digest.digest()
    }

    companion object {
        private const val PREFS_NAME = "belwezer_admin_auth"
        private const val KEY_HASH = "admin_pwd_hash"
        private const val KEY_SALT = "admin_pwd_salt"
        const val MIN_PASSWORD_LENGTH = 4
    }
}
