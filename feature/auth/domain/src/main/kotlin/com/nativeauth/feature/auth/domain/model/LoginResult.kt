package com.nativeauth.feature.auth.domain.model

import com.nativeauth.core.common.error.AppError

sealed interface LoginResult {
    data object Success : LoginResult
    data class Failure(val error: LoginError, val cause: Throwable? = null) : LoginResult
}

sealed interface LoginError {
    data class InvalidFields(
        val usernameOrEmail: LoginFieldError? = null,
        val password: LoginFieldError? = null,
    ) : LoginError
    data object InvalidCredentials : LoginError
    data object Storage : LoginError
    data class Technical(val error: AppError) : LoginError
}

enum class LoginFieldError { REQUIRED, TOO_LONG, REJECTED }
