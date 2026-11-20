package com.example.nativeposts.feature.posts.presentation.list

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
internal fun PostsRoute(onPostClick: (Int) -> Unit, viewModel: PostsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    PostsScreen(state = state, onRetry = viewModel::refresh, onPostClick = onPostClick)
}
