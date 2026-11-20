package com.example.nativeposts.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.example.nativeposts.feature.posts.presentation.navigation.PostDetail
import com.example.nativeposts.feature.posts.presentation.navigation.PostsList
import com.example.nativeposts.feature.posts.presentation.navigation.postsGraph

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = PostsList) {
        postsGraph(
            onPostClick = { id -> navController.navigate(PostDetail(id)) },
            onBack = { navController.popBackStack() },
        )
    }
}
