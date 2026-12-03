package com.nativeauth.feature.auth.presentation.register

import com.nativeauth.core.testing.coroutine.MainDispatcherRule
import com.nativeauth.feature.auth.domain.model.*
import com.nativeauth.feature.auth.domain.repository.AuthRepository
import com.nativeauth.feature.auth.domain.usecase.RegisterUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RegisterViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val success = RegisterResult.Success(RegisteredUser("c41ab378-035c-4f25-a383-62687ecdc493", "demo", "u@example.test"))
    private var calls = 0
    private var action: suspend () -> RegisterResult = { success }
    private val model = RegisterViewModel(RegisterUseCase(object : AuthRepository {
        override suspend fun login(usernameOrEmail: String, password: String): LoginResult = error("Unexpected login")
        override suspend fun register(username: String, email: String, password: String): RegisterResult {
            calls++
            return action()
        }
    }))
    private fun fill() {
        model.onUsernameChanged("demo")
        model.onEmailChanged("u@example.test")
        model.onPasswordChanged(" ".repeat(12))
    }

    @Test fun invalidInputShowsFieldsWithoutSending() = runTest {
        model.submit(); runCurrent()
        assertEquals(0, calls)
        assertNotNull(model.state.value.usernameError)
        assertNotNull(model.state.value.emailError)
        assertNotNull(model.state.value.passwordError)
        assertFalse(model.state.value.isLoading)
    }

    @Test fun blocksDuplicatesAndConsumesSuccessOnce() = runTest {
        val gate = CompletableDeferred<RegisterResult>()
        action = { gate.await() }
        fill(); model.submit(); model.submit()
        assertTrue(model.state.value.isLoading)
        model.onUsernameChanged("changed")
        model.onEmailChanged("changed@example.test")
        model.onPasswordChanged("changed")
        runCurrent()
        assertEquals(1, calls)
        assertEquals("demo", model.state.value.username)
        assertEquals("u@example.test", model.state.value.email)
        gate.complete(success); runCurrent()
        assertTrue(model.state.value.isSuccessful)
        assertEquals("", model.state.value.password)
        model.submit(); runCurrent()
        assertEquals(1, calls)
        assertTrue(model.consumeSuccess())
        assertFalse(model.consumeSuccess())
    }

    @Test fun failureAllowsEditAndExplicitRetry() = runTest {
        action = { RegisterResult.Failure(RegisterError.EmailAlreadyExists) }
        fill(); model.submit(); runCurrent()
        assertEquals(RegisterError.EmailAlreadyExists, model.state.value.error)
        assertEquals(1, calls)
        model.onEmailChanged("other@example.test")
        assertNull(model.state.value.error)
        action = { success }
        model.submit(); runCurrent()
        assertEquals(2, calls)
        assertTrue(model.consumeSuccess())
    }

    @Test fun cancellationClearsSensitiveStateAndIgnoresLateResult() = runTest {
        val gate = CompletableDeferred<Unit>()
        action = { withContext(NonCancellable) { gate.await(); success } }
        fill(); model.submit(); runCurrent()
        model.cancelAndClear()
        assertEquals("", model.state.value.password)
        assertFalse(model.state.value.isLoading)
        gate.complete(Unit); runCurrent()
        assertFalse(model.consumeSuccess())
        assertNull(model.state.value.error)
    }

    @Test fun oldCancellationCannotOverwriteNewRequest() = runTest {
        val first = CompletableDeferred<Unit>()
        val second = CompletableDeferred<RegisterResult>()
        action = { withContext(NonCancellable) { first.await(); success } }
        fill(); model.submit(); runCurrent()
        model.cancelAndClear()
        action = { second.await() }
        fill(); model.submit(); runCurrent()
        first.complete(Unit); runCurrent()
        assertTrue(model.state.value.isLoading)
        second.complete(success); runCurrent()
        assertTrue(model.consumeSuccess())
    }
}
