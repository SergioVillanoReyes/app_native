package com.nativeauth.feature.auth.domain.model

import com.nativeauth.core.common.error.AppError

sealed interface RegisterResult {
    data class Success(val user: RegisteredUser) : RegisterResult
    data class Failure(val error: RegisterError, val cause: Throwable? = null) : RegisterResult
}

sealed interface RegisterError {
    data class InvalidFields(
        val username: RegisterFieldError? = null,
        val email: RegisterFieldError? = null,
        val password: RegisterFieldError? = null,
    ) : RegisterError
    data object UsernameAlreadyExists : RegisterError
    data object EmailAlreadyExists : RegisterError
    data object Conflict : RegisterError
    data class Technical(val error: AppError) : RegisterError
}

enum class RegisterFieldError { REQUIRED, TOO_SHORT, TOO_LONG, INVALID_FORMAT, REJECTED }
