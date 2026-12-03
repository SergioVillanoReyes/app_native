package com.nativeauth.feature.auth.presentation.register

import com.nativeauth.feature.auth.domain.model.RegisterError
import com.nativeauth.feature.auth.domain.model.RegisterFieldError

data class RegisterUiState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val usernameError: RegisterFieldError? = null,
    val emailError: RegisterFieldError? = null,
    val passwordError: RegisterFieldError? = null,
    val error: RegisterError? = null,
    val isLoading: Boolean = false,
    val isSuccessful: Boolean = false,
)
