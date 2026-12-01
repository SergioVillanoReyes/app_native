package com.nativeauth.feature.auth.data.local

import androidx.test.ext.junit.runners.AndroidJUnit4
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.util.UUID
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AndroidKeystoreTokenCipherTest {
    private val alias = "nativeauth.test." + UUID.randomUUID()

    @After fun removeTestKey() {
        KeyStore.getInstance("AndroidKeyStore").apply { load(null); deleteEntry(alias) }
    }

    @Test fun roundTripReusesKeyAcrossInstancesAndRandomizesIv() {
        val plaintext = "fake-token-record".encodeToByteArray()
        val first = AndroidKeystoreTokenCipher(alias)
        val encrypted = first.encrypt(plaintext)
        val another = first.encrypt(plaintext)
        assertFalse(encrypted.contentEquals(another))
        assertArrayEquals(plaintext, AndroidKeystoreTokenCipher(alias).decrypt(encrypted))
        assertArrayEquals(plaintext, first.decrypt(another))
    }

    @Test fun rejectsTamperedCiphertextAndUnknownEnvelope() {
        val cipher = AndroidKeystoreTokenCipher(alias)
        val encrypted = cipher.encrypt("fake-token-record".encodeToByteArray())
        encrypted[encrypted.lastIndex] = (encrypted.last().toInt() xor 1).toByte()
        for (invalid in listOf(encrypted, byteArrayOf(99))) {
            try { cipher.decrypt(invalid); fail("Invalid envelope must fail") }
            catch (_: GeneralSecurityException) { }
        }
    }
}
