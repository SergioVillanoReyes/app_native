package com.nativeauth

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nativeauth.core.ui.theme.NativeAuthTheme
import com.nativeauth.feature.auth.domain.model.LoginError
import com.nativeauth.feature.auth.domain.model.LoginResult
import com.nativeauth.feature.auth.presentation.navigation.Login
import com.nativeauth.navigation.AppNavHost
import com.nativeauth.navigation.AppNavigationViewModel
import com.nativeauth.navigation.Home
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class AuthNavigationTest {
    @get:Rule(order = 0) val hilt = HiltAndroidRule(this)
    @get:Rule(order = 1) val compose = createAndroidComposeRule<MainActivity>()

    @Before fun setUp() { FakeAuthRepository.reset() }

    @Test fun opensLoginAndRestoresItAfterActivityRecreation() {
        compose.onNodeWithTag("login_username").assertIsDisplayed()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithTag("login_username").assertIsDisplayed()
        assertEquals(0, FakeAuthRepository.calls.get())
    }

    private fun submit() {
        compose.onNodeWithTag("login_username").performTextInput("test-user")
        compose.onNodeWithTag("login_password").performTextInput("test-password")
        compose.onNodeWithTag("login_submit").performClick()
        compose.waitForIdle()
    }

    @Test fun successOpensHomeAndRecreationDoesNotRepeatLogin() {
        submit()
        compose.onNodeWithText("Home").assertIsDisplayed()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("Home").assertIsDisplayed()
        assertEquals(1, FakeAuthRepository.calls.get())
    }

    @Test fun storageFailureKeepsLogin() {
        FakeAuthRepository.result = LoginResult.Failure(LoginError.Storage)
        submit()
        compose.onNodeWithTag("login_username").assertIsDisplayed()
        compose.onNodeWithText("No se pudo guardar el acceso. Inténtalo de nuevo.").assertIsDisplayed()
        assertEquals(1, FakeAuthRepository.calls.get())
    }

    @Test fun loginIsRemovedFromBackStack() {
        lateinit var controller: NavHostController
        compose.activity.setContent {
            NativeAuthTheme {
                controller = rememberNavController()
                AppNavHost(navController = controller)
            }
        }
        submit()
        compose.onNodeWithText("Home").assertIsDisplayed()
        compose.runOnIdle {
            assertTrue(controller.currentDestination!!.hasRoute<Home>())
            assertNull(controller.previousBackStackEntry)
            assertFalse(controller.popBackStack())
        }
    }

    @Test fun restoredHomeWithNewRamStateReturnsToLogin() {
        lateinit var controller: NavHostController
        compose.activity.setContent {
            NativeAuthTheme {
                controller = rememberNavController()
                AppNavHost(navController = controller)
            }
        }
        submit()
        compose.onNodeWithText("Home").assertIsDisplayed()
        var saved: Bundle? = null
        compose.runOnIdle { saved = controller.saveState() }
        val newProcessState = AppNavigationViewModel()
        compose.activity.setContent {
            NativeAuthTheme {
                val restored = rememberNavController()
                remember(restored) { restored.restoreState(saved); true }
                AppNavHost(navigationState = newProcessState, navController = restored)
            }
        }
        compose.onNodeWithTag("login_username").assertIsDisplayed()
        compose.runOnIdle { assertFalse(newProcessState.loginCompleted.value) }
        assertEquals(1, FakeAuthRepository.calls.get())
    }
}
