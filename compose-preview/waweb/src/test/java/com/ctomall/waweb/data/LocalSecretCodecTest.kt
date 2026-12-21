package com.ctomall.waweb.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalSecretCodecTest {
    private val key = ByteArray(32) { (it * 7 + 3).toByte() }

    @Test
    fun encryptDecryptRoundTripForCacheJson() {
        val plaintext = """{"version":1,"chats":[{"name":"测试会话","lastText":"你好"}]}"""
        val encrypted = LocalSecretCodec.encryptWithKey(plaintext, key)
        assertTrue(encrypted.startsWith(LocalSecretCodec.PREFIX))
        assertFalse(encrypted.contains("测试会话"))
        assertNotEquals(plaintext, encrypted)
        assertEquals(plaintext, LocalSecretCodec.decryptWithKey(encrypted, key))
    }

    @Test
    fun randomIvProducesDifferentCiphertext() {
        val plaintext = """{"serverToLocal":{"3EB09C21":"local-233a"}}"""
        val first = LocalSecretCodec.encryptWithKey(plaintext, key)
        val second = LocalSecretCodec.encryptWithKey(plaintext, key)
        assertNotEquals(first, second)
        assertEquals(plaintext, LocalSecretCodec.decryptWithKey(second, key))
    }

    @Test
    fun wrongKeyOrTamperedPayloadFailsClosed() {
        val encrypted = LocalSecretCodec.encryptWithKey("secret", key)
        val wrongKey = ByteArray(32) { (it + 1).toByte() }
        assertNull(LocalSecretCodec.decryptWithKey(encrypted, wrongKey))
        val tampered = encrypted.dropLast(2) + if (encrypted.endsWith("AA")) "BB" else "AA"
        assertNull(LocalSecretCodec.decryptWithKey(tampered, key))
    }

    @Test
    fun legacyPlaintextIsReturnedUnchangedAndNotMisdetected() {
        val legacy = """{"chats":[],"messages":[]}"""
        assertFalse(LocalSecretCodec.isEncrypted(legacy))
        assertEquals(legacy, LocalSecretCodec.decryptWithKey(legacy, key))
    }
}
