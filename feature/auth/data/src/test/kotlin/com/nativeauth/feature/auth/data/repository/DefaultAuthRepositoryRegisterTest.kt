package com.nativeauth.feature.auth.data.repository

import com.nativeauth.core.common.error.AppError
import com.nativeauth.feature.auth.data.local.AuthTokenStore
import com.nativeauth.feature.auth.data.local.StoredAuthTokens
import com.nativeauth.feature.auth.data.remote.AuthApi
import com.nativeauth.feature.auth.data.remote.dto.*
import com.nativeauth.feature.auth.domain.model.RegisterError
import com.nativeauth.feature.auth.domain.model.RegisterResult
import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Response

class DefaultAuthRepositoryRegisterTest {
    private val valid = RegisterResponseDto("c41ab378-035c-4f25-a383-62687ecdc493", "demo", "demo@example.test")
    private val store = object : AuthTokenStore {
        override suspend fun save(tokens: StoredAuthTokens): Unit = error("Registration must not save tokens")
        override suspend fun read(): StoredAuthTokens? = error("Registration must not read tokens")
    }
    private fun repository(action: suspend (RegisterRequestDto) -> Response<RegisterResponseDto>): DefaultAuthRepository =
        DefaultAuthRepository(object : AuthApi {
            override suspend fun login(request: LoginRequestDto): Response<LoginResponseDto> = error("Unexpected login")
            override suspend fun register(request: RegisterRequestDto): Response<RegisterResponseDto> = action(request)
        }, store, Json { ignoreUnknownKeys = true })

    @Test fun successPreservesInputAndDoesNotAccessTokenStore() = runTest {
        val result = repository {
            assertEquals(RegisterRequestDto("Demo", "User@example.test", " ".repeat(12)), it)
            Response.success(201, valid)
        }.register("Demo", "User@example.test", " ".repeat(12)) as RegisterResult.Success
        assertEquals(valid.id, result.user.id)
    }

    @Test fun only201WithValidBodyIsSuccessful() = runTest {
        for (response in listOf(Response.success(200, valid), Response.success<RegisterResponseDto>(201, null),
            Response.success(201, valid.copy(id = "bad")))) {
            val result = repository { response }.register("demo", "u@example.test", "password") as RegisterResult.Failure
            assertEquals(RegisterError.Technical(AppError.InvalidResponse), result.error)
        }
    }

    @Test fun mapsHttpFailuresWithoutAccessingTokenStore() = runTest {
        for ((code, body, expected) in listOf(
            Triple(400, "invalid", RegisterError.InvalidFields()),
            Triple(409, """{"code":"email_already_exists"}""", RegisterError.EmailAlreadyExists),
            Triple(500, "{}", RegisterError.Technical(AppError.Server(500))),
        )) {
            val result = repository { Response.error(code, body.toResponseBody("application/problem+json".toMediaType())) }
                .register("demo", "u@example.test", "password") as RegisterResult.Failure
            assertEquals(expected, result.error)
        }
    }

    @Test fun mapsNetworkTimeoutAndInvalidResponseWithCause() = runTest {
        for ((exception, error) in listOf(IOException() to AppError.NetworkUnavailable,
            SocketTimeoutException() to AppError.Timeout, SerializationException("bad") to AppError.InvalidResponse)) {
            val result = repository { throw exception }.register("demo", "u@example.test", "password") as RegisterResult.Failure
            assertEquals(RegisterError.Technical(error), result.error)
            assertSame(exception, result.cause)
        }
    }

    @Test fun propagatesCancellation() = runTest {
        val cancellation = CancellationException("test")
        try {
            repository { throw cancellation }.register("demo", "u@example.test", "password")
            fail("Expected cancellation")
        } catch (caught: CancellationException) { assertSame(cancellation, caught) }
    }
}
