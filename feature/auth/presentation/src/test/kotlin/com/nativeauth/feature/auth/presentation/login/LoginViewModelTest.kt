package com.nativeauth.feature.auth.presentation.login

import com.nativeauth.core.testing.coroutine.MainDispatcherRule
import com.nativeauth.feature.auth.domain.model.LoginError
import com.nativeauth.feature.auth.domain.model.LoginResult
import com.nativeauth.feature.auth.domain.repository.AuthRepository
import com.nativeauth.feature.auth.domain.usecase.LoginUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private var calls = 0
    private var action: suspend () -> LoginResult = { LoginResult.Success }
    private val viewModel = LoginViewModel(LoginUseCase(object : AuthRepository {
        override suspend fun register(username: String, email: String, password: String): com.nativeauth.feature.auth.domain.model.RegisterResult = error("Unexpected register")
        override suspend fun login(usernameOrEmail: String, password: String): LoginResult {
            calls++
            return action()
        }
    }))

    private fun fillForm() {
        viewModel.onUsernameChanged("test-user")
        viewModel.onPasswordChanged("test-password")
    }

    @Test fun emptyFormDoesNotCallRepositoryAndShowsFieldErrors() = runTest {
        viewModel.submit()
        runCurrent()
        assertEquals(0, calls)
        assertNotNull(viewModel.state.value.usernameError)
        assertNotNull(viewModel.state.value.passwordError)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test fun preventsDuplicatesAndEditsWhileOperationIsRunning() = runTest {
        val response = CompletableDeferred<LoginResult>()
        action = { response.await() }
        fillForm()
        viewModel.submit()
        viewModel.submit()
        viewModel.onPasswordChanged("different")
        runCurrent()
        assertEquals(1, calls)
        assertTrue(viewModel.state.value.isLoading)
        assertEquals("test-password", viewModel.state.value.password)
        response.complete(LoginResult.Success)
        runCurrent()
        assertTrue(viewModel.state.value.isSuccessful)
        assertEquals("", viewModel.state.value.password)
        viewModel.submit()
        runCurrent()
        assertEquals(1, calls)
    }

    @Test fun storageFailureAllowsExplicitRetryAndNeverSignalsSuccess() = runTest {
        action = { LoginResult.Failure(LoginError.Storage) }
        fillForm()
        viewModel.submit()
        runCurrent()
        assertEquals(LoginError.Storage, viewModel.state.value.error)
        assertFalse(viewModel.state.value.isSuccessful)
        assertFalse(viewModel.state.value.isLoading)
        action = { LoginResult.Success }
        viewModel.submit()
        runCurrent()
        assertEquals(2, calls)
        assertTrue(viewModel.state.value.isSuccessful)
    }

    @Test fun inputChangeClearsPreviousError() = runTest {
        action = { LoginResult.Failure(LoginError.InvalidCredentials) }
        fillForm()
        viewModel.submit()
        runCurrent()
        assertEquals(LoginError.InvalidCredentials, viewModel.state.value.error)
        viewModel.onUsernameChanged("another-test-user")
        assertNull(viewModel.state.value.error)
    }
}
