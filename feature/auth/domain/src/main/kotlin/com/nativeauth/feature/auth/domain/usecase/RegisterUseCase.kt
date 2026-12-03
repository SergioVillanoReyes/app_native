package com.nativeauth.feature.auth.domain.usecase

import com.nativeauth.feature.auth.domain.model.RegisterError
import com.nativeauth.feature.auth.domain.model.RegisterFieldError
import com.nativeauth.feature.auth.domain.model.RegisterResult
import com.nativeauth.feature.auth.domain.repository.AuthRepository

class RegisterUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(username: String, email: String, password: String): RegisterResult {
        val usernameError = when {
            username.isEmpty() -> RegisterFieldError.REQUIRED
            username.length < 3 -> RegisterFieldError.TOO_SHORT
            username.length > 32 -> RegisterFieldError.TOO_LONG
            !USERNAME.matches(username) -> RegisterFieldError.INVALID_FORMAT
            else -> null
        }
        val emailError = when {
            email.isEmpty() -> RegisterFieldError.REQUIRED
            email.length > 254 -> RegisterFieldError.TOO_LONG
            email != email.trim() || !EMAIL.matches(email) -> RegisterFieldError.INVALID_FORMAT
            else -> null
        }
        val passwordError = when {
            password.isEmpty() -> RegisterFieldError.REQUIRED
            password.length < 12 -> RegisterFieldError.TOO_SHORT
            password.length > 128 -> RegisterFieldError.TOO_LONG
            else -> null
        }
        if (usernameError != null || emailError != null || passwordError != null) {
            return RegisterResult.Failure(RegisterError.InvalidFields(usernameError, emailError, passwordError))
        }
        return repository.register(username, email, password)
    }

    private companion object {
        val USERNAME = Regex("[A-Za-z0-9._-]+")
        val EMAIL = Regex("""^[^\s<>@]+@[^\s<>@]+$""")
    }
}
