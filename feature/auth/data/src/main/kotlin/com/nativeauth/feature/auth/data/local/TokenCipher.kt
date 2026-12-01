package com.nativeauth.feature.auth.data.local

internal interface TokenCipher {
    fun encrypt(plaintext: ByteArray): ByteArray
    fun decrypt(envelope: ByteArray): ByteArray
}
