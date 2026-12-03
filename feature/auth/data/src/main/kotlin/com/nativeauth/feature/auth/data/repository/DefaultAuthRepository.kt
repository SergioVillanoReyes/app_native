package com.nativeauth.feature.auth.data.repository

import com.nativeauth.core.common.error.AppError
import com.nativeauth.core.common.result.AppResult
import com.nativeauth.core.network.error.networkResult
import com.nativeauth.feature.auth.data.local.AuthTokenStore
import com.nativeauth.feature.auth.data.mapper.mapRegisterError
import com.nativeauth.feature.auth.data.mapper.toRegisteredUser
import com.nativeauth.feature.auth.data.remote.dto.RegisterRequestDto
import com.nativeauth.feature.auth.domain.model.RegisterError
import com.nativeauth.feature.auth.domain.model.RegisterResult
import com.nativeauth.feature.auth.data.mapper.mapLoginError
import com.nativeauth.feature.auth.data.mapper.toStoredTokens
import com.nativeauth.feature.auth.data.remote.AuthApi
import com.nativeauth.feature.auth.data.remote.dto.LoginRequestDto
import com.nativeauth.feature.auth.domain.model.LoginError
import com.nativeauth.feature.auth.domain.model.LoginResult
import com.nativeauth.feature.auth.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.serialization.json.Json

internal class DefaultAuthRepository(
    private val api: AuthApi,
    private val store: AuthTokenStore,
    private val json: Json,
) : AuthRepository {
    override suspend fun register(username: String, email: String, password: String): RegisterResult {
        val remote = networkResult {
            val response = api.register(RegisterRequestDto(username, email, password))
            if (!response.isSuccessful) {
                return@networkResult RegisterResult.Failure(
                    mapRegisterError(response.code(), response.errorBody()?.use { it.string() }, json),
                )
            }
            val body = response.body()
            if (response.code() != 201 || body == null) {
                return@networkResult RegisterResult.Failure(RegisterError.Technical(AppError.InvalidResponse))
            }
            val user = body.toRegisteredUser()
            currentCoroutineContext().ensureActive()
            RegisterResult.Success(user)
        }
        return when (remote) {
            is AppResult.Success -> remote.value
            is AppResult.Failure -> RegisterResult.Failure(RegisterError.Technical(remote.error), remote.cause)
        }
    }

    override suspend fun login(usernameOrEmail: String, password: String): LoginResult {
        val remote = networkResult {
            val response = api.login(LoginRequestDto(usernameOrEmail, password))
            if (!response.isSuccessful || response.code() != 200) {
                return@networkResult RemoteResult.Rejected(
                    mapLoginError(response.code(), response.errorBody()?.use { it.string() }, json),
                )
            }
            val body = response.body() ?: return@networkResult RemoteResult.Rejected(
                LoginError.Technical(AppError.InvalidResponse),
            )
            RemoteResult.Accepted(body.toStoredTokens())
        }
        val tokens = when (remote) {
            is AppResult.Failure -> return LoginResult.Failure(LoginError.Technical(remote.error), remote.cause)
            is AppResult.Success -> when (val value = remote.value) {
                is RemoteResult.Rejected -> return LoginResult.Failure(value.error)
                is RemoteResult.Accepted -> value.tokens
            }
        }
        return try {
            store.save(tokens)
            currentCoroutineContext().ensureActive()
            LoginResult.Success
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            LoginResult.Failure(LoginError.Storage, exception)
        }
    }

    private sealed interface RemoteResult {
        data class Accepted(val tokens: com.nativeauth.feature.auth.data.local.StoredAuthTokens) : RemoteResult
        data class Rejected(val error: LoginError) : RemoteResult
    }
}
