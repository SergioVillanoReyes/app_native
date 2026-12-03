package com.nativeauth.feature.auth.domain.usecase

import com.nativeauth.feature.auth.domain.model.LoginError
import com.nativeauth.feature.auth.domain.model.LoginFieldError
import com.nativeauth.feature.auth.domain.model.LoginResult
import com.nativeauth.feature.auth.domain.repository.AuthRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class LoginUseCaseTest {
    private val requests = mutableListOf<Pair<String, String>>()
    private val useCase = LoginUseCase(object : AuthRepository {
        override suspend fun register(username: String, email: String, password: String): com.nativeauth.feature.auth.domain.model.RegisterResult = error("Unexpected register")
        override suspend fun login(usernameOrEmail: String, password: String): LoginResult {
            requests += usernameOrEmail to password
            return LoginResult.Success
        }
    })

    @Test fun rejectsBlankFieldsWithoutCallingRepository() = runTest {
        val result = useCase("   ", "") as LoginResult.Failure
        assertEquals(LoginError.InvalidFields(LoginFieldError.REQUIRED, LoginFieldError.REQUIRED), result.error)
        assertTrue(requests.isEmpty())
    }

    @Test fun rejectsBothExceededLimits() = runTest {
        val result = useCase("u".repeat(255), "p".repeat(129)) as LoginResult.Failure
        assertEquals(LoginError.InvalidFields(LoginFieldError.TOO_LONG, LoginFieldError.TOO_LONG), result.error)
        assertTrue(requests.isEmpty())
    }

    @Test fun acceptsExactLimits() = runTest {
        val username = "u".repeat(254)
        val password = "p".repeat(128)
        assertEquals(LoginResult.Success, useCase(username, password))
        assertEquals(listOf(username to password), requests)
    }

    @Test fun acceptsUsernameWithoutEmailAndDoesNotChangePassword() = runTest {
        assertEquals(LoginResult.Success, useCase("tester", "  test pass  "))
        assertEquals(listOf("tester" to "  test pass  "), requests)
    }

    @Test fun preservesRepositoryFailure() = runTest {
        val failure = LoginResult.Failure(LoginError.InvalidCredentials)
        val failingUseCase = LoginUseCase(object : AuthRepository {
        override suspend fun register(username: String, email: String, password: String): com.nativeauth.feature.auth.domain.model.RegisterResult = error("Unexpected register")
            override suspend fun login(usernameOrEmail: String, password: String): LoginResult = failure
        })
        assertSame(failure, failingUseCase("tester", "test-password"))
    }
}
