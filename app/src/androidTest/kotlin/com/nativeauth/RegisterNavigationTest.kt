package com.nativeauth

import androidx.activity.compose.setContent
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nativeauth.core.ui.theme.NativeAuthTheme
import com.nativeauth.feature.auth.domain.model.RegisterError
import com.nativeauth.feature.auth.domain.model.RegisterResult
import com.nativeauth.feature.auth.presentation.navigation.Login
import com.nativeauth.feature.auth.presentation.navigation.Register
import com.nativeauth.navigation.AppNavHost
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class RegisterNavigationTest {
    @get:Rule(order = 0) val hilt = HiltAndroidRule(this)
    @get:Rule(order = 1) val compose = createAndroidComposeRule<MainActivity>()
    private lateinit var controller: NavHostController

    @Before fun setUp() {
        FakeAuthRepository.reset()
    }

    // Keep MainActivity's composition for recreation tests so saveable keys stay identical.
    private fun observeNavigation() {
        compose.activity.setContent {
            NativeAuthTheme {
                controller = rememberNavController()
                AppNavHost(navController = controller)
            }
        }
    }

    private fun open() {
        compose.onNodeWithTag("login_register").performScrollTo().performClick()
        compose.onNodeWithTag("register_username").assertIsDisplayed()
    }

    private fun submit() {
        compose.onNodeWithTag("register_username").performTextInput("demo")
        compose.onNodeWithTag("register_email").performTextInput("u@example.test")
        compose.onNodeWithTag("register_password").performScrollTo().performTextInput(" ".repeat(12))
        Espresso.closeSoftKeyboard()
        compose.onNodeWithTag("register_submit").performScrollTo().performClick()
    }

    private fun assertOnlyLogin(inspectHistory: Boolean = true) {
        compose.onNodeWithTag("login_username").assertIsDisplayed()
        if (inspectHistory) compose.runOnIdle {
            assertTrue(controller.currentDestination!!.hasRoute<Login>())
            assertNull(controller.previousBackStackEntry)
        }
        assertEquals(0, FakeAuthRepository.calls.get())
    }

    @Test fun repeatedOpenAndReturnDoesNotAccumulateDestinations() {
        observeNavigation()
        repeat(3) {
            open()
            compose.onNodeWithTag("register_back").performScrollTo().performClick()
            assertOnlyLogin()
        }
    }

    @Test fun systemBackReturnsToExistingLogin() {
        observeNavigation()
        open()
        Espresso.pressBack()
        assertOnlyLogin()
    }

    @Test fun successfulRegisterReturnsWithoutLoginOrDuplicateSubmissionOnRecreation() {
        open(); submit()
        assertOnlyLogin(inspectHistory = false)
        assertEquals(1, FakeAuthRepository.registerCalls.get())
        assertEquals(listOf("demo", "u@example.test", " ".repeat(12)), FakeAuthRepository.registerInput)
        compose.activityRule.scenario.recreate()
        compose.onNodeWithTag("login_username").assertIsDisplayed()
        assertEquals(1, FakeAuthRepository.registerCalls.get())
        assertEquals(0, FakeAuthRepository.calls.get())
    }

    @Test fun conflictStaysInRegisterWithLocalizedMessage() {
        observeNavigation()
        FakeAuthRepository.registerResult = RegisterResult.Failure(RegisterError.EmailAlreadyExists)
        open(); submit()
        compose.onNodeWithText("El correo electrónico ya está registrado.").performScrollTo().assertIsDisplayed()
        compose.runOnIdle { assertTrue(controller.currentDestination!!.hasRoute<Register>()) }
        assertEquals(1, FakeAuthRepository.registerCalls.get())
    }

    @Test fun returnDuringPendingRequestPreventsLateNavigation() {
        observeNavigation()
        val gate = CompletableDeferred<Unit>()
        FakeAuthRepository.registerGate = gate
        open(); submit()
        compose.waitUntil { FakeAuthRepository.registerCalls.get() == 1 }
        compose.onNodeWithTag("register_back").performScrollTo().performClick()
        assertOnlyLogin()
        gate.complete(Unit)
        compose.waitForIdle()
        assertOnlyLogin()
    }

    @Test fun recreationWhilePendingDoesNotRepeatPost() {
        val gate = CompletableDeferred<Unit>()
        FakeAuthRepository.registerGate = gate
        open(); submit()
        compose.waitUntil { FakeAuthRepository.registerCalls.get() == 1 }
        compose.activityRule.scenario.recreate()
        compose.onNodeWithTag("register_submit").assertIsNotEnabled()
        assertEquals(1, FakeAuthRepository.registerCalls.get())
        gate.complete(Unit)
        compose.onNodeWithTag("login_username").assertIsDisplayed()
        assertEquals(1, FakeAuthRepository.registerCalls.get())
        assertEquals(0, FakeAuthRepository.calls.get())
    }

    @Test fun pendingLoginDisablesRegistrationUntilExplicitRetry() {
        val gate = CompletableDeferred<Unit>()
        FakeAuthRepository.loginGate = gate
        FakeAuthRepository.result = com.nativeauth.feature.auth.domain.model.LoginResult.Failure(
            com.nativeauth.feature.auth.domain.model.LoginError.InvalidCredentials,
        )
        compose.onNodeWithTag("login_username").performTextInput("qa_demo")
        compose.onNodeWithTag("login_password").performTextInput("synthetic password")
        Espresso.closeSoftKeyboard()
        compose.onNodeWithTag("login_submit").performScrollTo().performClick()
        compose.waitUntil { FakeAuthRepository.calls.get() == 1 }
        compose.onNodeWithTag("login_register").performScrollTo().assertIsNotEnabled()
        compose.onNodeWithTag("register_username").assertDoesNotExist()
        assertEquals(0, FakeAuthRepository.registerCalls.get())
        gate.complete(Unit)
        compose.onNodeWithTag("login_register").assertIsEnabled().performClick()
        compose.onNodeWithTag("register_username").assertIsDisplayed()
        assertEquals(1, FakeAuthRepository.calls.get())
    }
}
