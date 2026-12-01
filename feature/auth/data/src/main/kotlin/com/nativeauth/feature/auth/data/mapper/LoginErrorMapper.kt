package com.nativeauth.feature.auth.data.mapper

import com.nativeauth.core.common.error.AppError
import com.nativeauth.feature.auth.data.remote.dto.LoginProblemDto
import com.nativeauth.feature.auth.domain.model.LoginError
import com.nativeauth.feature.auth.domain.model.LoginFieldError
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

internal fun mapLoginError(code: Int, body: String?, json: Json): LoginError = when (code) {
    400 -> {
        val problem = try {
            body?.let { json.decodeFromString<LoginProblemDto>(it) }
        } catch (_: SerializationException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
        LoginError.InvalidFields(
            usernameOrEmail = if (problem?.errors?.containsKey("UsernameOrEmail") == true) {
                LoginFieldError.REJECTED
            } else null,
            password = if (problem?.errors?.containsKey("Password") == true) {
                LoginFieldError.REJECTED
            } else null,
        )
    }
    401 -> LoginError.InvalidCredentials
    403 -> LoginError.Technical(AppError.Unauthorized)
    404 -> LoginError.Technical(AppError.NotFound)
    else -> LoginError.Technical(AppError.Server(code))
}
