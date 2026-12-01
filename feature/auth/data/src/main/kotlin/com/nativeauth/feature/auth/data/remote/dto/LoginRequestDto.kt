package com.nativeauth.feature.auth.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class LoginRequestDto(val usernameOrEmail: String, val password: String)
