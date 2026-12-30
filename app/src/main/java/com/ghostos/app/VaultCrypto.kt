package com.ghostos.app

import android.content.Context
import android.util.Base64
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

internal object VaultCrypto {
    private const val PREFS = "ghost_vault"
    private const val ITERATIONS = 150000

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun isConfigured(context: Context): Boolean = prefs(context).contains("salt")

    fun initialize(context: Context, pin: String): Boolean {
        return try {
            val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
            val key = derive(pin, salt)
            val encrypted = encrypt("[]", key)
            prefs(context).edit()
                .putString("salt", Base64.encodeToString(salt, Base64.NO_WRAP))
                .putString("iv", Base64.encodeToString(encrypted.first, Base64.NO_WRAP))
                .putString("data", Base64.encodeToString(encrypted.second, Base64.NO_WRAP))
                .apply()
            true
        } catch (_: Exception) { false }
    }

    fun unlock(context: Context, pin: String): String? = try {
        val p = prefs(context)
        val salt = Base64.decode(p.getString("salt", null) ?: return null, Base64.NO_WRAP)
        val iv = Base64.decode(p.getString("iv", null) ?: return null, Base64.NO_WRAP)
        val data = Base64.decode(p.getString("data", null) ?: return null, Base64.NO_WRAP)
        decrypt(iv, data, derive(pin, salt))
    } catch (_: Exception) { null }

    fun save(context: Context, pin: String, json: String): Boolean = try {
        val p = prefs(context)
        val salt = Base64.decode(p.getString("salt", null) ?: return false, Base64.NO_WRAP)
        val encrypted = encrypt(json, derive(pin, salt))
        p.edit()
            .putString("iv", Base64.encodeToString(encrypted.first, Base64.NO_WRAP))
            .putString("data", Base64.encodeToString(encrypted.second, Base64.NO_WRAP))
            .apply()
        true
    } catch (_: Exception) { false }

    private fun derive(pin: String, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(pin.toCharArray(), salt, ITERATIONS, 256)
        val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        spec.clearPassword()
        return SecretKeySpec(bytes, "AES")
    }

    private fun encrypt(value: String, key: SecretKeySpec): Pair<ByteArray, ByteArray> {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key)
        return Pair(cipher.iv, cipher.doFinal(value.toByteArray(Charsets.UTF_8)))
    }

    private fun decrypt(iv: ByteArray, data: ByteArray, key: SecretKeySpec): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
        return String(cipher.doFinal(data), Charsets.UTF_8)
    }
}
