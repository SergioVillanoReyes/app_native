package com.nativeauth.feature.auth.data.mapper

import com.nativeauth.feature.auth.data.local.StoredAuthTokens
import com.nativeauth.feature.auth.data.remote.dto.LoginResponseDto
import java.time.Instant
import kotlinx.serialization.SerializationException

internal fun LoginResponseDto.toStoredTokens(): StoredAuthTokens {
    if (accessToken.isBlank() || !tokenType.equals("Bearer", ignoreCase = true)) {
        throw SerializationException("Invalid authentication response")
    }
    try {
        Instant.parse(expiresAtUtc)
    } catch (_: java.time.format.DateTimeParseException) {
        throw SerializationException("Invalid authentication expiry")
    }
    return StoredAuthTokens(accessToken, tokenType, expiresAtUtc)
}
