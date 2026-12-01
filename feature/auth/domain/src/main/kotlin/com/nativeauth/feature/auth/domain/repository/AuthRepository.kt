package com.nativeauth.feature.auth.domain.repository

import com.nativeauth.feature.auth.domain.model.LoginResult

interface AuthRepository {
    suspend fun login(usernameOrEmail: String, password: String): LoginResult
}
