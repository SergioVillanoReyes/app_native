package com.nativeauth.feature.auth.data.local

import kotlinx.serialization.Serializable

@Serializable
internal data class StoredAuthTokens(
    val accessToken: String,
    val tokenType: String,
    val expiresAtUtc: String,
)
