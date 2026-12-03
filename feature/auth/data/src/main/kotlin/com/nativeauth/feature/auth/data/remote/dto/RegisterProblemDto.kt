package com.nativeauth.feature.auth.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class RegisterProblemDto(val errors: Map<String, List<String>> = emptyMap(), val code: String? = null)
