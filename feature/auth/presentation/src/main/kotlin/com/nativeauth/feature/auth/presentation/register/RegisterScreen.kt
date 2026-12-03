package com.nativeauth.feature.auth.presentation.register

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
import com.nativeauth.feature.auth.domain.model.RegisterError
import com.nativeauth.feature.auth.domain.model.RegisterFieldError
import com.nativeauth.feature.auth.presentation.R

@Composable
fun RegisterScreen(
    state: RegisterUiState,
    onUsernameChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onBack: () -> Unit,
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
                        RegisterForm(state, onUsernameChanged, onEmailChanged, onPasswordChanged, onSubmit, onBack,
                            Modifier.weight(1f), compact = false)
                    }
                } else {
                    Column(Modifier.widthIn(max = design.dimensions.formMaxWidth).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(layout.mainSpacing),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        BrandLogo()
                        RegisterForm(state, onUsernameChanged, onEmailChanged, onPasswordChanged, onSubmit, onBack,
                            Modifier.fillMaxWidth(), compact = layout.width == WindowWidth.Compact)
                    }
                }
            }
        }
    }
}

@Composable
private fun RegisterForm(
    state: RegisterUiState,
    onUsernameChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier,
    compact: Boolean,
) {
    val design = NativeDesignSystem.current
    GlassSurface(modifier) {
        Column(Modifier.padding(if (compact) design.spacing.xLarge else design.spacing.xxLarge),
            verticalArrangement = Arrangement.spacedBy(design.spacing.large)) {
            Text(stringResource(R.string.register_title), modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineSmall)
            NativeTextField(
                value = state.username,
                onValueChange = onUsernameChanged,
                modifier = Modifier.fillMaxWidth().testTag("register_username"),
                enabled = !state.isLoading && !state.isSuccessful,
                label = { Text(stringResource(R.string.register_username)) },
                singleLine = true,
                isError = state.usernameError != null,
                supportingText = state.usernameError?.let { error ->
                    { Text(fieldMessage(error, RegisterField.USERNAME)) }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            )
            NativeTextField(
                value = state.email,
                onValueChange = onEmailChanged,
                modifier = Modifier.fillMaxWidth().testTag("register_email"),
                enabled = !state.isLoading && !state.isSuccessful,
                label = { Text(stringResource(R.string.register_email)) },
                singleLine = true,
                isError = state.emailError != null,
                supportingText = state.emailError?.let { error ->
                    { Text(fieldMessage(error, RegisterField.EMAIL)) }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            )
            NativeTextField(
                value = state.password,
                onValueChange = onPasswordChanged,
                modifier = Modifier.fillMaxWidth().testTag("register_password"),
                enabled = !state.isLoading && !state.isSuccessful,
                label = { Text(stringResource(R.string.register_password)) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                isError = state.passwordError != null,
                supportingText = state.passwordError?.let { error ->
                    { Text(fieldMessage(error, RegisterField.PASSWORD)) }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            )
            state.error?.let { error -> Text(errorMessage(error), color = MaterialTheme.colorScheme.error) }
            if (state.isLoading) CircularProgressIndicator(
                Modifier.align(Alignment.CenterHorizontally).testTag("register_loading"),
            )
            NativePrimaryButton(onClick = onSubmit,
                modifier = Modifier.fillMaxWidth().testTag("register_submit"),
                enabled = !state.isLoading && !state.isSuccessful) {
                Text(stringResource(R.string.register_submit))
            }
            TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth().testTag("register_back")) {
                Text(stringResource(R.string.register_back))
            }
        }
    }
}

private enum class RegisterField { USERNAME, EMAIL, PASSWORD }

@Composable
private fun fieldMessage(error: RegisterFieldError, field: RegisterField): String = stringResource(
    when (error) {
        RegisterFieldError.REQUIRED -> R.string.register_required
        RegisterFieldError.REJECTED -> R.string.register_field_rejected
        RegisterFieldError.TOO_SHORT -> if (field == RegisterField.PASSWORD) R.string.register_password_too_short
            else R.string.register_username_too_short
        RegisterFieldError.TOO_LONG -> when (field) {
            RegisterField.USERNAME -> R.string.register_username_too_long
            RegisterField.EMAIL -> R.string.register_email_too_long
            RegisterField.PASSWORD -> R.string.register_password_too_long
        }
        RegisterFieldError.INVALID_FORMAT -> if (field == RegisterField.EMAIL) R.string.register_email_invalid
            else R.string.register_username_invalid
    },
)

@Composable
private fun errorMessage(error: RegisterError): String = when (error) {
    is RegisterError.InvalidFields -> stringResource(R.string.register_invalid_fields)
    RegisterError.UsernameAlreadyExists -> stringResource(R.string.register_username_exists)
    RegisterError.EmailAlreadyExists -> stringResource(R.string.register_email_exists)
    RegisterError.Conflict -> stringResource(R.string.register_conflict)
    is RegisterError.Technical -> error.error.userMessage()
}
