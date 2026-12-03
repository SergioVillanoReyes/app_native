package com.nativeauth.feature.auth.presentation.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nativeauth.feature.auth.domain.model.RegisterError
import com.nativeauth.feature.auth.domain.model.RegisterResult
import com.nativeauth.feature.auth.domain.usecase.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
internal class RegisterViewModel @Inject constructor(private val register: RegisterUseCase) : ViewModel() {
    private val mutableState = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = mutableState.asStateFlow()
    private var request: Job? = null
    private var generation = 0L

    fun onUsernameChanged(value: String) {
        if (state.value.isLoading || state.value.isSuccessful) return
        mutableState.update { it.copy(username = value, usernameError = null, error = null) }
    }

    fun onEmailChanged(value: String) {
        if (state.value.isLoading || state.value.isSuccessful) return
        mutableState.update { it.copy(email = value, emailError = null, error = null) }
    }

    fun onPasswordChanged(value: String) {
        if (state.value.isLoading || state.value.isSuccessful) return
        mutableState.update { it.copy(password = value, passwordError = null, error = null) }
    }

    fun submit() {
        val snapshot = state.value
        if (snapshot.isLoading || snapshot.isSuccessful) return
        val active = ++generation
        mutableState.update {
            it.copy(isLoading = true, error = null, usernameError = null, emailError = null, passwordError = null)
        }
        request = viewModelScope.launch {
            try {
                val result = register(snapshot.username, snapshot.email, snapshot.password)
                if (generation != active) return@launch
                when (result) {
                    is RegisterResult.Success -> mutableState.update {
                        it.copy(password = "", isLoading = false, isSuccessful = true)
                    }
                    is RegisterResult.Failure -> {
                        val fields = result.error as? RegisterError.InvalidFields
                        mutableState.update {
                            it.copy(isLoading = false, usernameError = fields?.username, emailError = fields?.email,
                                passwordError = fields?.password, error = result.error)
                        }
                    }
                }
            } catch (exception: CancellationException) {
                if (generation == active) mutableState.update { it.copy(isLoading = false) }
                throw exception
            }
        }
    }

    fun consumeSuccess(): Boolean {
        if (!state.value.isSuccessful) return false
        mutableState.update { it.copy(isSuccessful = false) }
        return true
    }

    fun cancelAndClear() {
        generation++
        request?.cancel()
        request = null
        mutableState.update { it.copy(password = "", isLoading = false, isSuccessful = false) }
    }
}
