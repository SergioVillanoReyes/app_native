package com.nativeauth.feature.auth.presentation.login

import com.nativeauth.feature.auth.domain.model.LoginError
import com.nativeauth.feature.auth.domain.model.LoginFieldError

data class LoginUiState(
    val usernameOrEmail: String = "",
    val password: String = "",
    val usernameError: LoginFieldError? = null,
    val passwordError: LoginFieldError? = null,
    val error: LoginError? = null,
    val isLoading: Boolean = false,
    val isSuccessful: Boolean = false,
)
