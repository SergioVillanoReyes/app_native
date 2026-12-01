package com.nativeauth.feature.auth.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.nativeauth.core.common.coroutine.DispatcherProvider
import java.util.Base64
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.coroutines.flow.first

internal class DataStoreAuthTokenStore(
    private val dataStore: DataStore<Preferences>,
    private val cipher: TokenCipher,
    private val json: Json,
    private val dispatchers: DispatcherProvider,
) : AuthTokenStore {
    override suspend fun save(tokens: StoredAuthTokens): Unit = withContext(dispatchers.io) {
        val plaintext = json.encodeToString(tokens).encodeToByteArray()
        val encrypted = try {
            cipher.encrypt(plaintext)
        } finally {
            plaintext.fill(0)
        }
        val encoded = Base64.getEncoder().encodeToString(encrypted)
        dataStore.edit { it[RECORD] = encoded }
        Unit
    }

    override suspend fun read(): StoredAuthTokens? = withContext(dispatchers.io) {
        val encoded = dataStore.data.first()[RECORD] ?: return@withContext null
        val plaintext = cipher.decrypt(Base64.getDecoder().decode(encoded))
        try {
            json.decodeFromString<StoredAuthTokens>(plaintext.decodeToString())
        } finally {
            plaintext.fill(0)
        }
    }

    private companion object {
        val RECORD = stringPreferencesKey("encrypted_auth_record_v1")
    }
}
