package com.nativeauth.feature.auth.presentation.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.nativeauth.core.ui.error.userMessage
import com.nativeauth.feature.auth.domain.model.LoginError
import com.nativeauth.feature.auth.domain.model.LoginFieldError
import com.nativeauth.feature.auth.presentation.R

@Composable
fun LoginScreen(
    state: LoginUiState,
    onUsernameChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.safeDrawingPadding().imePadding()
                .verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(stringResource(R.string.login_title), style = MaterialTheme.typography.headlineMedium)
            OutlinedTextField(
                value = state.usernameOrEmail,
                onValueChange = onUsernameChanged,
                modifier = Modifier.fillMaxWidth().testTag("login_username"),
                enabled = !state.isLoading && !state.isSuccessful,
                label = { Text(stringResource(R.string.login_username)) },
                singleLine = true,
                isError = state.usernameError != null,
                supportingText = state.usernameError?.let { error ->
                    { Text(fieldMessage(error, isPassword = false)) }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            )
            OutlinedTextField(
                value = state.password,
                onValueChange = onPasswordChanged,
                modifier = Modifier.fillMaxWidth().testTag("login_password"),
                enabled = !state.isLoading && !state.isSuccessful,
                label = { Text(stringResource(R.string.login_password)) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                isError = state.passwordError != null,
                supportingText = state.passwordError?.let { error ->
                    { Text(fieldMessage(error, isPassword = true)) }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            )
            state.error?.let { error ->
                Text(errorMessage(error), color = MaterialTheme.colorScheme.error)
            }
            if (state.isLoading) CircularProgressIndicator(Modifier.testTag("login_loading"))
            Button(
                onClick = onSubmit,
                modifier = Modifier.fillMaxWidth().testTag("login_submit"),
                enabled = !state.isLoading && !state.isSuccessful,
            ) { Text(stringResource(R.string.login_submit)) }
        }
    }
}

@Composable
private fun fieldMessage(error: LoginFieldError, isPassword: Boolean): String = stringResource(
    when (error) {
        LoginFieldError.REQUIRED -> R.string.login_required
        LoginFieldError.REJECTED -> R.string.login_field_rejected
        LoginFieldError.TOO_LONG -> if (isPassword) R.string.login_password_too_long else R.string.login_username_too_long
    },
)

@Composable
private fun errorMessage(error: LoginError): String = when (error) {
    is LoginError.InvalidFields -> stringResource(R.string.login_invalid_fields)
    LoginError.InvalidCredentials -> stringResource(R.string.login_invalid_credentials)
    LoginError.Storage -> stringResource(R.string.login_storage_error)
    is LoginError.Technical -> error.error.userMessage()
}
