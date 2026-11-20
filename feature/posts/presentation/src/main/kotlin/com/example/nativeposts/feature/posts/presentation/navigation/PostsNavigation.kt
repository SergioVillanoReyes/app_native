package com.example.nativeposts.feature.posts.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.nativeposts.feature.posts.presentation.detail.PostDetailRoute
import com.example.nativeposts.feature.posts.presentation.list.PostsRoute
import kotlinx.serialization.Serializable

@Serializable
data object PostsList

@Serializable
data class PostDetail(val id: Int)

fun NavGraphBuilder.postsGraph(onPostClick: (Int) -> Unit, onBack: () -> Unit) {
    composable<PostsList> { PostsRoute(onPostClick) }
    composable<PostDetail> { PostDetailRoute(onBack) }
}
