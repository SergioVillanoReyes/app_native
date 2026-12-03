package com.nativeauth.feature.auth.data.mapper

import com.nativeauth.core.common.error.AppError
import com.nativeauth.feature.auth.data.remote.dto.RegisterProblemDto
import com.nativeauth.feature.auth.domain.model.RegisterError
import com.nativeauth.feature.auth.domain.model.RegisterFieldError
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

internal fun mapRegisterError(code: Int, body: String?, json: Json): RegisterError {
    val problem = if (code == 400 || code == 409) {
        try {
            body?.let { json.decodeFromString<RegisterProblemDto>(it) }
        } catch (_: SerializationException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
    } else null
    return when (code) {
        400 -> RegisterError.InvalidFields(
            username = if (problem?.errors?.containsKey("Username") == true) RegisterFieldError.REJECTED else null,
            email = if (problem?.errors?.containsKey("Email") == true) RegisterFieldError.REJECTED else null,
            password = if (problem?.errors?.containsKey("Password") == true) RegisterFieldError.REJECTED else null,
        )
        409 -> when (problem?.code) {
            "username_already_exists" -> RegisterError.UsernameAlreadyExists
            "email_already_exists" -> RegisterError.EmailAlreadyExists
            else -> RegisterError.Conflict
        }
        401, 403 -> RegisterError.Technical(AppError.Unauthorized)
        404 -> RegisterError.Technical(AppError.NotFound)
        else -> RegisterError.Technical(AppError.Server(code))
    }
}
