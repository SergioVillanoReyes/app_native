package com.example.nativeposts.feature.posts.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.nativeposts.core.common.result.AppResult
import com.example.nativeposts.feature.posts.domain.usecase.GetPostDetailUseCase
import com.example.nativeposts.feature.posts.presentation.navigation.PostDetail
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class PostDetailViewModel internal constructor(
    private val postId: Int,
    private val getPostDetail: GetPostDetailUseCase,
) : ViewModel() {
    @Inject
    constructor(savedStateHandle: SavedStateHandle, getPostDetail: GetPostDetailUseCase) : this(
        postId = savedStateHandle.toRoute<PostDetail>().id,
        getPostDetail = getPostDetail,
    )

    private val _uiState = MutableStateFlow<PostDetailUiState>(PostDetailUiState.Loading)
    val uiState = _uiState.asStateFlow()
    private var loadJob: Job? = null

    init { refresh() }

    fun refresh() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = PostDetailUiState.Loading
            _uiState.value = when (val result = getPostDetail(postId)) {
                is AppResult.Success -> PostDetailUiState.Content(result.value)
                is AppResult.Failure -> PostDetailUiState.Error(result.error)
            }
        }
    }
}
