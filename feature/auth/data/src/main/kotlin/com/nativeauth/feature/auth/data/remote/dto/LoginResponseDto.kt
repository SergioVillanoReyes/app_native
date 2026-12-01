package com.nativeauth.feature.auth.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class LoginResponseDto(
    val accessToken: String,
    val tokenType: String,
    val expiresAtUtc: String,
)
