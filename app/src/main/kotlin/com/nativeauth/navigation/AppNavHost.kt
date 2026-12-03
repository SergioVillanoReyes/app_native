package com.nativeauth.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.nativeauth.feature.auth.presentation.navigation.Register
import com.nativeauth.feature.auth.presentation.navigation.Login
import com.nativeauth.feature.auth.presentation.navigation.authGraph
import com.nativeauth.feature.home.HomeRoute
import kotlinx.serialization.Serializable

@Serializable
internal data object Home

@Composable
internal fun AppNavHost(
    navigationState: AppNavigationViewModel = viewModel(),
    navController: NavHostController = rememberNavController(),
) {
    val loginCompleted by navigationState.loginCompleted.collectAsStateWithLifecycle()
    NavHost(navController = navController, startDestination = Login) {
        authGraph(onLoginCompleted = {
            if (navController.currentDestination?.hasRoute<Login>() == true) {
                navigationState.onLoginCompleted()
                navController.navigate(Home) {
                    popUpTo<Login> { inclusive = true }
                    launchSingleTop = true
                }
            }
        }, onOpenRegister = {
            val entry = navController.currentBackStackEntry
            if (entry?.destination?.hasRoute<Login>() == true && entry.lifecycle.currentState == Lifecycle.State.RESUMED) {
                navController.navigate(Register) { launchSingleTop = true }
            }
        }, onBackToLogin = {
            if (navController.currentDestination?.hasRoute<Register>() == true) {
                navController.popBackStack<Login>(inclusive = false)
            }
        })
        composable<Home> {
            if (loginCompleted) {
                HomeRoute()
            } else {
                LaunchedEffect(Unit) {
                    navController.navigate(Login) {
                        popUpTo(navController.graph.id) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            }
        }
    }
}
