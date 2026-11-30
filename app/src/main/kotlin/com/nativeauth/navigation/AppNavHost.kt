package com.nativeauth.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.nativeauth.feature.auth.presentation.navigation.Login
import com.nativeauth.feature.auth.presentation.navigation.authGraph

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Login) {
        authGraph()
    }
}
