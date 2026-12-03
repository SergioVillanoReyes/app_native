package com.nativeauth.feature.auth.presentation.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.nativeauth.feature.auth.presentation.login.LoginRoute
import com.nativeauth.feature.auth.presentation.register.RegisterRoute
import kotlinx.serialization.Serializable

@Serializable
data object Login

@Serializable
data object Register

private const val TRANSITION_DURATION_MS = 300

fun NavGraphBuilder.authGraph(
    onLoginCompleted: () -> Unit,
    onOpenRegister: () -> Unit,
    onBackToLogin: () -> Unit,
) {
    composable<Login>(
        enterTransition = {
            if (initialState.destination.hasRoute<Register>()) {
                slideInHorizontally(tween(TRANSITION_DURATION_MS, easing = FastOutSlowInEasing)) { -it }
            } else null
        },
        exitTransition = {
            if (targetState.destination.hasRoute<Register>()) {
                slideOutHorizontally(tween(TRANSITION_DURATION_MS, easing = FastOutSlowInEasing)) { -it }
            } else null
        },
        popEnterTransition = {
            if (initialState.destination.hasRoute<Register>()) {
                slideInHorizontally(tween(TRANSITION_DURATION_MS, easing = FastOutSlowInEasing)) { -it }
            } else null
        },
        popExitTransition = { null },
    ) { LoginRoute(onLoginCompleted, onOpenRegister) }
    composable<Register>(
        enterTransition = {
            if (initialState.destination.hasRoute<Login>()) {
                slideInHorizontally(tween(TRANSITION_DURATION_MS, easing = FastOutSlowInEasing)) { it }
            } else null
        },
        exitTransition = {
            if (targetState.destination.hasRoute<Login>()) {
                slideOutHorizontally(tween(TRANSITION_DURATION_MS, easing = FastOutSlowInEasing)) { it }
            } else null
        },
        popEnterTransition = { null },
        popExitTransition = {
            if (targetState.destination.hasRoute<Login>()) {
                slideOutHorizontally(tween(TRANSITION_DURATION_MS, easing = FastOutSlowInEasing)) { it }
            } else null
        },
    ) { RegisterRoute(onBackToLogin) }
}
