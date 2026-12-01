package com.nativeauth.feature.auth.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.nativeauth.feature.auth.presentation.login.LoginRoute
import kotlinx.serialization.Serializable

@Serializable
data object Login

fun NavGraphBuilder.authGraph(onLoginCompleted: () -> Unit) {
    composable<Login> { LoginRoute(onLoginCompleted) }
}
