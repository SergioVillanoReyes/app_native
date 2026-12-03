package com.nativeauth.feature.auth.presentation.register

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nativeauth.core.identity.BrandId
import com.nativeauth.core.identity.BrandRegistry
import com.nativeauth.core.ui.theme.GlassTreatment
import com.nativeauth.core.ui.theme.NativeAuthTheme
import com.nativeauth.feature.auth.domain.model.RegisterError
import com.nativeauth.feature.auth.domain.model.RegisterFieldError
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RegisterScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun fieldsCallbacksPasswordMaskAndReturn() {
        val state = mutableStateOf(RegisterUiState())
        var submits = 0
        var backs = 0
        compose.setContent {
            NativeAuthTheme {
                RegisterScreen(state.value,
                    { state.value = state.value.copy(username = it) },
                    { state.value = state.value.copy(email = it) },
                    { state.value = state.value.copy(password = it) }, { submits++ }, { backs++ })
            }
        }
        compose.onNodeWithTag("register_username").performTextInput("demo")
        compose.onNodeWithTag("register_email").performTextInput("u@example.test")
        compose.onNodeWithTag("register_password").performScrollTo().performTextInput(" ".repeat(12))
        compose.onNodeWithTag("register_password").assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Password))
        compose.onNodeWithTag("register_submit").performScrollTo().performClick()
        compose.onNodeWithTag("register_back").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(1, submits); assertEquals(1, backs)
            assertEquals("demo", state.value.username)
            assertEquals("u@example.test", state.value.email)
            assertEquals(" ".repeat(12), state.value.password)
        }
    }

    @Test fun loadingDisablesEditingAndSubmitButAllowsReturn() {
        compose.setContent { NativeAuthTheme { RegisterScreen(RegisterUiState(isLoading = true), {}, {}, {}, {}, {}) } }
        for (tag in listOf("register_username", "register_email", "register_password", "register_submit")) {
            compose.onNodeWithTag(tag).assertIsNotEnabled()
        }
        compose.onNodeWithTag("register_loading").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("register_back").performScrollTo().assertIsEnabled()
    }

    @Test fun localizedErrorsAndActionsRemainAccessibleWithLargeText() {
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 2f)) {
                NativeAuthTheme(identity = BrandRegistry.resolve(BrandId.AURORA), dark = true, glassTreatment = GlassTreatment.Opaque) {
                    RegisterScreen(RegisterUiState(passwordError = RegisterFieldError.TOO_SHORT,
                        error = RegisterError.EmailAlreadyExists), {}, {}, {}, {}, {})
                }
            }
        }
        compose.onNodeWithText("Usa al menos 12 caracteres.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("El correo electrónico ya está registrado.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("register_submit").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("register_back").performScrollTo().assertIsDisplayed()
    }
}
