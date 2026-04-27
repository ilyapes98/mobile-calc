package com.example.task1calculator.auth

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class SecurePasscodeRepository(
    appContext: Context
) : PasscodeRepository {
    private val preferences = EncryptedSharedPreferences.create(
        appContext,
        FILE_NAME,
        MasterKey.Builder(appContext).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    override fun isInitialized(): Boolean {
        return preferences.contains(KEY_SALT) && preferences.contains(KEY_HASH) && preferences.contains(KEY_KDF_ITERATIONS)
    }

    override fun verifyPasscode(passcode: String): Boolean {
        val salt: String = preferences.getString(KEY_SALT, null) ?: return false
        val expectedHash: String = preferences.getString(KEY_HASH, null) ?: return false
        val iterations: Int = preferences.getInt(KEY_KDF_ITERATIONS, DEFAULT_KDF_ITERATIONS)
        val actualHash: String = computePbkdf2(passcode = passcode, saltHex = salt, iterations = iterations)
        return MessageDigest.isEqual(expectedHash.toByteArray(Charsets.UTF_8), actualHash.toByteArray(Charsets.UTF_8))
    }

    override fun savePasscode(passcode: String) {
        val salt: String = generateSalt()
        val hash: String = computePbkdf2(passcode = passcode, saltHex = salt, iterations = DEFAULT_KDF_ITERATIONS)
        preferences.edit()
            .putString(KEY_SALT, salt)
            .putString(KEY_HASH, hash)
            .putInt(KEY_KDF_ITERATIONS, DEFAULT_KDF_ITERATIONS)
            .apply()
    }

    override fun clearPasscode() {
        preferences.edit().remove(KEY_SALT).remove(KEY_HASH).remove(KEY_KDF_ITERATIONS).apply()
    }

    private fun generateSalt(): String {
        val bytes = ByteArray(SALT_LENGTH_BYTES)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString(separator = "") { each -> "%02x".format(each) }
    }

    private fun computePbkdf2(passcode: String, saltHex: String, iterations: Int): String {
        val saltBytes: ByteArray = saltHex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        val spec = PBEKeySpec(passcode.toCharArray(), saltBytes, iterations, DERIVED_KEY_BITS)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val derived: ByteArray = factory.generateSecret(spec).encoded
        return derived.joinToString(separator = "") { each -> "%02x".format(each) }
    }

    override fun getAuthPolicy(): AuthPolicy {
        val failedAttempts: Int = preferences.getInt(KEY_FAILED_ATTEMPTS, 0)
        val lockedUntil: Long = preferences.getLong(KEY_LOCKED_UNTIL, 0L)
        return AuthPolicy(failedAttempts = failedAttempts, lockedUntilEpochMillis = lockedUntil)
    }

    override fun saveAuthPolicy(policy: AuthPolicy) {
        preferences.edit()
            .putInt(KEY_FAILED_ATTEMPTS, policy.failedAttempts)
            .putLong(KEY_LOCKED_UNTIL, policy.lockedUntilEpochMillis)
            .apply()
    }

    private companion object {
        private const val FILE_NAME: String = "secure_passcode"
        private const val KEY_SALT: String = "salt"
        private const val KEY_HASH: String = "hash"
        private const val KEY_KDF_ITERATIONS: String = "kdf_iterations"
        private const val KEY_FAILED_ATTEMPTS: String = "failed_attempts"
        private const val KEY_LOCKED_UNTIL: String = "locked_until"
        private const val SALT_LENGTH_BYTES: Int = 16
        private const val DEFAULT_KDF_ITERATIONS: Int = 120_000
        private const val DERIVED_KEY_BITS: Int = 256
    }
}

