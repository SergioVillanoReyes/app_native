package com.nativeauth.feature.auth.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class LoginProblemDto(val errors: Map<String, List<String>> = emptyMap())
