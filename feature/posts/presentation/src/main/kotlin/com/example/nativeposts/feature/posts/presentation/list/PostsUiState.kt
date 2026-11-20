package com.example.nativeposts.feature.posts.presentation.list

import com.example.nativeposts.core.common.error.AppError
import com.example.nativeposts.feature.posts.domain.model.Post

sealed interface PostsUiState {
    data object Loading : PostsUiState
    data object Empty : PostsUiState
    data class Content(val posts: List<Post>) : PostsUiState
    data class Error(val error: AppError) : PostsUiState
}
