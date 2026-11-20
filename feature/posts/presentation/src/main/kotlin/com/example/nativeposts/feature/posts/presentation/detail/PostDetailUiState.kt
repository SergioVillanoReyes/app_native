package com.example.nativeposts.feature.posts.presentation.detail

import com.example.nativeposts.core.common.error.AppError
import com.example.nativeposts.feature.posts.domain.model.Post

sealed interface PostDetailUiState {
    data object Loading : PostDetailUiState
    data class Content(val post: Post) : PostDetailUiState
    data class Error(val error: AppError) : PostDetailUiState
}
