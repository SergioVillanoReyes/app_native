package com.nativeauth.feature.auth.domain.repository

import com.nativeauth.feature.auth.domain.model.RegisterResult
import com.nativeauth.feature.auth.domain.model.LoginResult

interface AuthRepository {
    suspend fun register(username: String, email: String, password: String): RegisterResult
    suspend fun login(usernameOrEmail: String, password: String): LoginResult
}
