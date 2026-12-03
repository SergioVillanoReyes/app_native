package com.nativeauth.feature.auth.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class RegisterRequestDto(val username: String, val email: String, val password: String)
