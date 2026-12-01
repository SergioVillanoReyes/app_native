package com.nativeauth.feature.auth.domain.usecase

import com.nativeauth.feature.auth.domain.model.LoginError
import com.nativeauth.feature.auth.domain.model.LoginFieldError
import com.nativeauth.feature.auth.domain.model.LoginResult
import com.nativeauth.feature.auth.domain.repository.AuthRepository

class LoginUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(usernameOrEmail: String, password: String): LoginResult {
        val usernameError = validate(usernameOrEmail, 254)
        val passwordError = validate(password, 128)
        if (usernameError != null || passwordError != null) {
            return LoginResult.Failure(LoginError.InvalidFields(usernameError, passwordError))
        }
        return repository.login(usernameOrEmail, password)
    }

    private fun validate(value: String, maximum: Int): LoginFieldError? = when {
        value.isBlank() -> LoginFieldError.REQUIRED
        value.length > maximum -> LoginFieldError.TOO_LONG
        else -> null
    }
}
