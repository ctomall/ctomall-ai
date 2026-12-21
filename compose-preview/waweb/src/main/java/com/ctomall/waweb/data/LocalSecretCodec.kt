package com.ctomall.waweb.data

import android.content.Context
import com.glass.chat.StoreKey
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * v1.3.0 at-rest privacy hardening for local cache / server-id mapping.
 *
 * The 32-byte data key comes from the existing Android Keystore-backed
 * [StoreKey] (hardware-protected alias `glass_store_key`), so no new key
 * material is stored in plaintext. Files are `CTENC1:` + Base64(12B IV + GCM
 * ciphertext/tag). Legacy plaintext JSON files are still readable and are
 * re-written encrypted on the next persist; a failed decrypt never deletes
 * the file and returns null instead.
 */
object LocalSecretCodec {
    const val PREFIX = "CTENC1:"
    private const val IV_LENGTH = 12
    private const val TAG_BITS = 128

    @Volatile
    private var cachedKey: ByteArray? = null

    private fun keyFor(context: Context): ByteArray? {
        cachedKey?.let { return it }
        synchronized(this) {
            cachedKey?.let { return it }
            val hex = runCatching { StoreKey.hex(context.applicationContext) }.getOrNull().orEmpty()
            if (hex.length != 64) return null
            val key = ByteArray(32) { i ->
                hex.substring(i * 2, i * 2 + 2).toInt(16).toByte()
            }
            cachedKey = key
            return key
        }
    }

    fun isEncrypted(stored: String): Boolean = stored.startsWith(PREFIX)

    internal fun encryptWithKey(plaintext: String, key: ByteArray): String {
        require(key.size == 32) { "AES-256 key required" }
        val iv = ByteArray(IV_LENGTH)
        SecureRandom().nextBytes(iv)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(TAG_BITS, iv))
        val sealed = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
        val combined = iv + sealed
        val b64 = Base64.getEncoder().encodeToString(combined)
        return PREFIX + b64
    }

    internal fun decryptWithKey(payload: String, key: ByteArray): String? {
        if (!payload.startsWith(PREFIX)) return payload
        return runCatching {
            require(key.size == 32) { "AES-256 key required" }
            val combined = Base64.getDecoder().decode(payload.removePrefix(PREFIX))
            require(combined.size > IV_LENGTH + 16) { "ciphertext too short" }
            val iv = combined.copyOfRange(0, IV_LENGTH)
            val sealed = combined.copyOfRange(IV_LENGTH, combined.size)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(TAG_BITS, iv))
            String(cipher.doFinal(sealed), Charsets.UTF_8)
        }.getOrNull()
    }

    /** Encrypt with the Android Keystore data key; plaintext fallback only if Keystore is unavailable. */
    fun encrypt(context: Context, plaintext: String): String {
        val key = keyFor(context) ?: return plaintext
        return runCatching { encryptWithKey(plaintext, key) }.getOrElse { plaintext }
    }

    /** Decrypts an encrypted payload; returns plaintext unchanged for legacy plaintext input; null on failure. */
    fun decrypt(context: Context, stored: String): String? {
        if (!stored.startsWith(PREFIX)) return stored
        val key = keyFor(context) ?: return null
        return decryptWithKey(stored, key)
    }
}
