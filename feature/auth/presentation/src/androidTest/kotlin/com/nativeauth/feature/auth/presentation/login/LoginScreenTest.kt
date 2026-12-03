package com.nativeauth.feature.auth.presentation.login

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.test.performScrollTo
import com.nativeauth.core.identity.BrandId
import com.nativeauth.core.identity.BrandRegistry
import com.nativeauth.core.ui.theme.GlassTreatment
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
                    {},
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
            NativeAuthTheme { LoginScreen(LoginUiState(isLoading = true), {}, {}, {}, {}) }
        }
        compose.onNodeWithTag("login_username").assertIsNotEnabled()
        compose.onNodeWithTag("login_password").assertIsNotEnabled()
        compose.onNodeWithTag("login_submit").assertIsNotEnabled()
        compose.onNodeWithTag("login_register").assertIsNotEnabled()
        compose.onNodeWithTag("login_loading").assertIsDisplayed()
        val loaderBounds = compose.onNodeWithTag("login_loading").fetchSemanticsNode().boundsInRoot
        val buttonBounds = compose.onNodeWithTag("login_submit").fetchSemanticsNode().boundsInRoot
        assertEquals("Loading indicator must share the form action's horizontal center",
            buttonBounds.center.x, loaderBounds.center.x, 1f)
    }

    @Test fun showsStorageErrorWithoutTechnicalCause() {
        compose.setContent {
            NativeAuthTheme { LoginScreen(LoginUiState(error = LoginError.Storage), {}, {}, {}, {}) }
        }
        compose.onNodeWithText("No se pudo guardar el acceso. Inténtalo de nuevo.").assertIsDisplayed()
    }

    @Test fun independentLoginKeepsErrorsAndSubmitAccessibleWithLargeText() {
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 2f)) {
                NativeAuthTheme(identity = BrandRegistry.resolve(BrandId.AURORA), dark = true,
                    glassTreatment = GlassTreatment.Opaque) {
                    LoginScreen(LoginUiState(usernameError = LoginFieldError.REQUIRED,
                        error = LoginError.Storage), {}, {}, {}, {})
                }
            }
        }
        compose.onNodeWithTag("app_header").assertDoesNotExist()
        compose.onNodeWithText("No se pudo guardar el acceso. Inténtalo de nuevo.")
            .performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("login_submit").performScrollTo().assertIsDisplayed()
    }

    @Test fun registerActionAppearsBelowSubmitAndInvokesCallback() {
        var registrations = 0
        compose.setContent {
            NativeAuthTheme { LoginScreen(LoginUiState(), {}, {}, {}, { registrations++ }) }
        }
        compose.onNodeWithTag("login_register").performScrollTo().assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(1, registrations) }
        val submit = compose.onNodeWithTag("login_submit").fetchSemanticsNode().boundsInRoot
        val register = compose.onNodeWithTag("login_register").fetchSemanticsNode().boundsInRoot
        org.junit.Assert.assertTrue(register.top >= submit.bottom)
    }

}
