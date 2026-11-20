package com.example.nativeposts.feature.posts.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nativeposts.core.common.result.AppResult
import com.example.nativeposts.feature.posts.domain.usecase.GetPostsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class PostsViewModel @Inject constructor(private val getPosts: GetPostsUseCase) : ViewModel() {
    private val _uiState = MutableStateFlow<PostsUiState>(PostsUiState.Loading)
    val uiState = _uiState.asStateFlow()
    private var loadJob: Job? = null

    init { refresh() }

    fun refresh() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = PostsUiState.Loading
            _uiState.value = when (val result = getPosts()) {
                is AppResult.Success -> if (result.value.isEmpty()) PostsUiState.Empty
                    else PostsUiState.Content(result.value)
                is AppResult.Failure -> PostsUiState.Error(result.error)
            }
        }
    }
}
