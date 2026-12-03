package com.nativeauth.feature.auth.data.repository

import com.nativeauth.core.common.error.AppError
import com.nativeauth.feature.auth.data.local.AuthTokenStore
import com.nativeauth.feature.auth.data.local.StoredAuthTokens
import com.nativeauth.feature.auth.data.remote.AuthApi
import com.nativeauth.feature.auth.data.remote.dto.LoginRequestDto
import com.nativeauth.feature.auth.data.remote.dto.LoginResponseDto
import com.nativeauth.feature.auth.domain.model.LoginError
import com.nativeauth.feature.auth.domain.model.LoginFieldError
import com.nativeauth.feature.auth.domain.model.LoginResult
import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Response

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class DefaultAuthRepositoryTest {
    private val json = Json { ignoreUnknownKeys = true }
    private val valid = LoginResponseDto("fake-token", "Bearer", "2026-11-30T18:15:00Z")
    private val saved = mutableListOf<StoredAuthTokens>()
    private var saveAction: suspend (StoredAuthTokens) -> Unit = { saved += it }
    private val store = object : AuthTokenStore {
        override suspend fun save(tokens: StoredAuthTokens) { saveAction(tokens) }
        override suspend fun read(): StoredAuthTokens? = saved.lastOrNull()
    }

    private fun repository(action: suspend () -> Response<LoginResponseDto>): DefaultAuthRepository =
        DefaultAuthRepository(object : AuthApi {
            override suspend fun register(request: com.nativeauth.feature.auth.data.remote.dto.RegisterRequestDto): Response<com.nativeauth.feature.auth.data.remote.dto.RegisterResponseDto> = error("Unexpected register")
            override suspend fun login(request: LoginRequestDto): Response<LoginResponseDto> = action()
        }, store, json)

    @Test fun successWaitsUntilStorageCompletes() = runTest {
        val gate = CompletableDeferred<Unit>()
        saveAction = { gate.await(); saved += it }
        val result = async { repository { Response.success(valid) }.login("test", "pass") }
        runCurrent()
        assertFalse(result.isCompleted)
        gate.complete(Unit)
        assertEquals(LoginResult.Success, result.await())
        assertEquals(StoredAuthTokens(valid.accessToken, valid.tokenType, valid.expiresAtUtc), saved.single())
    }

    @Test fun maps400FieldsWithoutReturningServerText() = runTest {
        val body = """{"errors":{"UsernameOrEmail":["private detail"],"Password":["private detail"]},"traceId":"ignored"}"""
        val result = repository { errorResponse(400, body) }.login("test", "pass") as LoginResult.Failure
        assertEquals(LoginError.InvalidFields(LoginFieldError.REJECTED, LoginFieldError.REJECTED), result.error)
        assertTrue(saved.isEmpty())
    }

    @Test fun handlesMalformed400WithGeneralValidationError() = runTest {
        val result = repository { errorResponse(400, "invalid") }.login("test", "pass") as LoginResult.Failure
        assertEquals(LoginError.InvalidFields(), result.error)
    }

    @Test fun maps401And500WithoutSaving() = runTest {
        assertEquals(LoginError.InvalidCredentials,
            (repository { errorResponse(401, "{}") }.login("test", "pass") as LoginResult.Failure).error)
        assertEquals(LoginError.Technical(AppError.Server(500)),
            (repository { errorResponse(500, "{}") }.login("test", "pass") as LoginResult.Failure).error)
        assertTrue(saved.isEmpty())
    }

    @Test fun mapsNetworkAndTimeout() = runTest {
        for ((exception, error) in listOf(IOException() to AppError.NetworkUnavailable, SocketTimeoutException() to AppError.Timeout)) {
            val result = repository { throw exception }.login("test", "pass") as LoginResult.Failure
            assertEquals(LoginError.Technical(error), result.error)
            assertSame(exception, result.cause)
        }
    }

    @Test fun rejectsInvalidSuccessBeforeSaving() = runTest {
        for (invalid in listOf(valid.copy(accessToken = ""), valid.copy(tokenType = "Other"), valid.copy(expiresAtUtc = "invalid"))) {
            val result = repository { Response.success(invalid) }.login("test", "pass") as LoginResult.Failure
            assertEquals(LoginError.Technical(AppError.InvalidResponse), result.error)
        }
        assertTrue(saved.isEmpty())
    }

    @Test fun diskIOExceptionIsStorageFailureNotNetworkFailure() = runTest {
        val exception = IOException("simulated storage failure")
        saveAction = { throw exception }
        val result = repository { Response.success(valid) }.login("test", "pass") as LoginResult.Failure
        assertEquals(LoginError.Storage, result.error)
        assertSame(exception, result.cause)
    }

    @Test fun propagatesCancellationFromNetworkAndStorage() = runTest {
        val exception = CancellationException("test cancellation")
        try {
            repository { throw exception }.login("test", "pass")
            fail("Cancellation must propagate")
        } catch (caught: CancellationException) { assertSame(exception, caught) }
        saveAction = { throw exception }
        try {
            repository { Response.success(valid) }.login("test", "pass")
            fail("Cancellation must propagate")
        } catch (caught: CancellationException) { assertSame(exception, caught) }
    }

    private fun errorResponse(code: Int, body: String): Response<LoginResponseDto> =
        Response.error(code, body.toResponseBody("application/json".toMediaType()))
}
