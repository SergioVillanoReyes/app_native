package com.nativeauth.feature.auth.presentation.login

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nativeauth.core.ui.theme.NativeAuthTheme
import com.nativeauth.feature.auth.domain.model.LoginError
import com.nativeauth.feature.auth.domain.model.LoginFieldError
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun sendsFormCallbacksAndShowsLocalizedValidation() {
        val state = mutableStateOf(LoginUiState())
        var submissions = 0
        compose.setContent {
            NativeAuthTheme {
                LoginScreen(
                    state.value,
                    { state.value = state.value.copy(usernameOrEmail = it) },
                    { state.value = state.value.copy(password = it) },
                    { submissions++ },
                )
            }
        }
        compose.onNodeWithTag("login_username").performTextInput("test-user")
        compose.onNodeWithTag("login_password").performTextInput("test-password")
        compose.onNodeWithTag("login_submit").performClick()
        compose.runOnIdle {
            assertEquals(1, submissions)
            assertEquals("test-user", state.value.usernameOrEmail)
            assertEquals("test-password", state.value.password)
            state.value = state.value.copy(usernameError = LoginFieldError.TOO_LONG)
        }
        compose.onNodeWithText("Usa como máximo 254 caracteres.").assertIsDisplayed()
    }

    @Test fun blocksFormAndShowsProgressWhileLoading() {
        compose.setContent {
            NativeAuthTheme { LoginScreen(LoginUiState(isLoading = true), {}, {}, {}) }
        }
        compose.onNodeWithTag("login_username").assertIsNotEnabled()
        compose.onNodeWithTag("login_password").assertIsNotEnabled()
        compose.onNodeWithTag("login_submit").assertIsNotEnabled()
        compose.onNodeWithTag("login_loading").assertIsDisplayed()
    }

    @Test fun showsStorageErrorWithoutTechnicalCause() {
        compose.setContent {
            NativeAuthTheme { LoginScreen(LoginUiState(error = LoginError.Storage), {}, {}, {}) }
        }
        compose.onNodeWithText("No se pudo guardar el acceso. Inténtalo de nuevo.").assertIsDisplayed()
    }
}
