package com.nativeauth.feature.auth.domain.usecase

import com.nativeauth.feature.auth.domain.model.*
import com.nativeauth.feature.auth.domain.repository.AuthRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class RegisterUseCaseTest {
    private val requests = mutableListOf<List<String>>()
    private val success = RegisterResult.Success(RegisteredUser("c41ab378-035c-4f25-a383-62687ecdc493", "demo", "demo@example.test"))
    private val useCase = RegisterUseCase(object : AuthRepository {
        override suspend fun login(usernameOrEmail: String, password: String): LoginResult = error("Unexpected login")
        override suspend fun register(username: String, email: String, password: String): RegisterResult {
            requests += listOf(username, email, password)
            return success
        }
    })

    @Test fun requiredFieldsNeverReachRepository() = runTest {
        val result = useCase("", "", "") as RegisterResult.Failure
        assertEquals(RegisterError.InvalidFields(RegisterFieldError.REQUIRED, RegisterFieldError.REQUIRED,
            RegisterFieldError.REQUIRED), result.error)
        assertTrue(requests.isEmpty())
    }

    @Test fun usernameBoundariesAndAllowedCharacters() = runTest {
        for (name in listOf("abc", "a".repeat(32), "AZaz09._-")) assertEquals(success, useCase(name, "u@example.test", "p".repeat(12)))
        val count = requests.size
        for (name in listOf("ab", "a".repeat(33), "a b", "ábc", "niño", " abc", "abc ", "a@b")) {
            assertNotNull(((useCase(name, "u@example.test", "p".repeat(12)) as RegisterResult.Failure).error as RegisterError.InvalidFields).username)
        }
        assertEquals(count, requests.size)
    }

    @Test fun emailBoundariesAndFormatting() = runTest {
        val maximum = "a".repeat(241) + "@example.test"
        assertEquals(254, maximum.length)
        assertEquals(success, useCase("demo", maximum, "p".repeat(12)))
        for (email in listOf("a$maximum", "invalid", "@domain", "local@", "a@@b", "Juan <a@example.test>", " a@example.test", "a@example.test ", "a b@example.test")) {
            assertNotNull(((useCase("demo", email, "p".repeat(12)) as RegisterResult.Failure).error as RegisterError.InvalidFields).email)
        }
        assertEquals(1, requests.size)
    }

    @Test fun passwordLimitsAndSpacesArePreserved() = runTest {
        for (password in listOf("p".repeat(12), "p".repeat(128), " ".repeat(12), "  pass word  ")) {
            assertEquals(success, useCase("Demo", "User@example.test", password))
            assertEquals(listOf("Demo", "User@example.test", password), requests.last())
        }
        for (password in listOf("p".repeat(11), "p".repeat(129))) {
            assertNotNull(((useCase("demo", "u@example.test", password) as RegisterResult.Failure).error as RegisterError.InvalidFields).password)
        }
        assertEquals(4, requests.size)
    }
}
