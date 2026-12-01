package com.nativeauth.feature.auth.data.local

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.nio.ByteBuffer
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

internal class AndroidKeystoreTokenCipher(
    private val keyAlias: String = "nativeauth.login.tokens.v1",
) : TokenCipher {
    private val lock = Any()

    override fun encrypt(plaintext: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, encryptionKey())
        val iv = cipher.iv
        val ciphertext = cipher.doFinal(plaintext)
        return ByteBuffer.allocate(2 + iv.size + ciphertext.size)
            .put(VERSION).put(iv.size.toByte()).put(iv).put(ciphertext).array()
    }

    override fun decrypt(envelope: ByteArray): ByteArray {
        if (envelope.size < 2 || envelope[0] != VERSION) {
            throw GeneralSecurityException("Unsupported token envelope")
        }
        val ivSize = envelope[1].toInt() and 0xff
        if (ivSize != 12 || envelope.size < 2 + ivSize + 16) {
            throw GeneralSecurityException("Invalid token envelope")
        }
        val iv = envelope.copyOfRange(2, 2 + ivSize)
        val ciphertext = envelope.copyOfRange(2 + ivSize, envelope.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, existingKey(), GCMParameterSpec(128, iv))
        return cipher.doFinal(ciphertext)
    }

    private fun encryptionKey(): SecretKey = synchronized(lock) {
        val store = keyStore()
        if (store.containsAlias(keyAlias)) {
            store.getKey(keyAlias, null) as? SecretKey
                ?: throw GeneralSecurityException("Invalid token key")
        } else {
            KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, PROVIDER).apply {
                init(
                    KeyGenParameterSpec.Builder(
                        keyAlias,
                        KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
                    ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                        .setKeySize(256)
                        .setRandomizedEncryptionRequired(true)
                        .build(),
                )
            }.generateKey()
        }
    }

    private fun existingKey(): SecretKey = synchronized(lock) {
        keyStore().getKey(keyAlias, null) as? SecretKey
            ?: throw GeneralSecurityException("Token key unavailable")
    }

    private fun keyStore(): KeyStore = KeyStore.getInstance(PROVIDER).apply { load(null) }

    private companion object {
        const val PROVIDER = "AndroidKeyStore"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val VERSION: Byte = 1
    }
}
