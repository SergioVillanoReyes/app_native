package com.nativeauth.feature.auth.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nativeauth.feature.auth.domain.model.LoginError
import com.nativeauth.feature.auth.domain.model.LoginResult
import com.nativeauth.feature.auth.domain.usecase.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
internal class LoginViewModel @Inject constructor(private val login: LoginUseCase) : ViewModel() {
    private val mutableState = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = mutableState.asStateFlow()

    fun onUsernameChanged(value: String) {
        if (state.value.isLoading || state.value.isSuccessful) return
        mutableState.update { it.copy(usernameOrEmail = value, usernameError = null, error = null) }
    }

    fun onPasswordChanged(value: String) {
        if (state.value.isLoading || state.value.isSuccessful) return
        mutableState.update { it.copy(password = value, passwordError = null, error = null) }
    }

    fun submit() {
        val snapshot = state.value
        if (snapshot.isLoading || snapshot.isSuccessful) return
        mutableState.update { it.copy(isLoading = true, error = null, usernameError = null, passwordError = null) }
        viewModelScope.launch {
            try {
                when (val result = login(snapshot.usernameOrEmail, snapshot.password)) {
                    LoginResult.Success -> mutableState.update {
                        it.copy(password = "", isLoading = false, isSuccessful = true)
                    }
                    is LoginResult.Failure -> {
                        val fields = result.error as? LoginError.InvalidFields
                        mutableState.update {
                            it.copy(
                                isLoading = false,
                                usernameError = fields?.usernameOrEmail,
                                passwordError = fields?.password,
                                error = result.error,
                            )
                        }
                    }
                }
            } catch (exception: CancellationException) {
                mutableState.update { it.copy(isLoading = false) }
                throw exception
            }
        }
    }
}
