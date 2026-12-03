package com.nativeauth.feature.auth.presentation.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.nativeauth.core.ui.components.BrandBackdrop
import com.nativeauth.core.ui.components.BrandLogo
import com.nativeauth.core.ui.components.GlassSurface
import com.nativeauth.core.ui.components.NativePrimaryButton
import com.nativeauth.core.ui.components.NativeTextField
import com.nativeauth.core.ui.error.userMessage
import com.nativeauth.core.ui.layout.ResponsiveLayout
import com.nativeauth.core.ui.layout.WindowWidth
import com.nativeauth.core.ui.theme.NativeDesignSystem
import com.nativeauth.feature.auth.domain.model.LoginError
import com.nativeauth.feature.auth.domain.model.LoginFieldError
import com.nativeauth.feature.auth.presentation.R

@Composable
fun LoginScreen(
    state: LoginUiState,
    onUsernameChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onRegister: () -> Unit,
) {
    val design = NativeDesignSystem.current
    BrandBackdrop {
        ResponsiveLayout(Modifier.fillMaxSize().safeDrawingPadding().imePadding()) { layout ->
            val twoColumns = layout.width == WindowWidth.Expanded && !layout.compactHeight &&
                LocalDensity.current.fontScale < 1.5f
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(layout.outerMargin),
                verticalArrangement = if (layout.compactHeight) Arrangement.Top else Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally) {
                if (twoColumns) {
                    Row(Modifier.widthIn(max = design.dimensions.loginMaxWidth).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(design.spacing.section),
                        verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) { BrandLogo() }
                        LoginForm(state, onUsernameChanged, onPasswordChanged, onSubmit, onRegister,
                            Modifier.weight(1f), compact = false)
                    }
                } else {
                    Column(Modifier.widthIn(max = design.dimensions.formMaxWidth).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(layout.mainSpacing),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        BrandLogo()
                        LoginForm(state, onUsernameChanged, onPasswordChanged, onSubmit, onRegister,
                            Modifier.fillMaxWidth(), compact = layout.width == WindowWidth.Compact)
                    }
                }
            }
        }
    }
}

@Composable
private fun LoginForm(
    state: LoginUiState,
    onUsernameChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onRegister: () -> Unit,
    modifier: Modifier,
    compact: Boolean,
) {
    val design = NativeDesignSystem.current
    GlassSurface(modifier) {
        Column(Modifier.padding(if (compact) design.spacing.xLarge else design.spacing.xxLarge),
            verticalArrangement = Arrangement.spacedBy(design.spacing.large)) {
            NativeTextField(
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
            NativeTextField(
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
            state.error?.let { error -> Text(errorMessage(error), color = MaterialTheme.colorScheme.error) }
            if (state.isLoading) CircularProgressIndicator(
                Modifier.align(Alignment.CenterHorizontally).testTag("login_loading"),
            )
            NativePrimaryButton(onClick = onSubmit,
                modifier = Modifier.fillMaxWidth().testTag("login_submit"),
                enabled = !state.isLoading && !state.isSuccessful) {
                Text(stringResource(R.string.login_submit))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.login_register_prompt))
                TextButton(onClick = onRegister, modifier = Modifier.testTag("login_register"),
                    enabled = !state.isLoading && !state.isSuccessful) {
                    Text(stringResource(R.string.login_register_action))
                }
            }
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
