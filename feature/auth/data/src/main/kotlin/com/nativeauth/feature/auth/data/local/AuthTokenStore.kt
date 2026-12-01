package com.nativeauth.feature.auth.data.local

internal interface AuthTokenStore {
    suspend fun save(tokens: StoredAuthTokens)
    suspend fun read(): StoredAuthTokens?
}
