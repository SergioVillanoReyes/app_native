package com.nativeauth.feature.auth.data.mapper

import com.nativeauth.feature.auth.data.remote.dto.RegisterResponseDto
import com.nativeauth.feature.auth.domain.model.RegisteredUser
import kotlinx.serialization.SerializationException

private val UUID_FORMAT = Regex("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}")

internal fun RegisterResponseDto.toRegisteredUser(): RegisteredUser {
    if (!UUID_FORMAT.matches(id) || username.isBlank() || email.isBlank()) {
        throw SerializationException("Invalid registration response")
    }
    return RegisteredUser(id, username, email)
}
