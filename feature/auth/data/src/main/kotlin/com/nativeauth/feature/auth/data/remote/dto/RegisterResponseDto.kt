package com.nativeauth.feature.auth.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class RegisterResponseDto(val id: String, val username: String, val email: String)
