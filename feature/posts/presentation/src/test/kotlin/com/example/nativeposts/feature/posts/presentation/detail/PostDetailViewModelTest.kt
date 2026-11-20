package com.example.nativeposts.feature.posts.presentation.detail

import com.example.nativeposts.core.common.error.AppError
import com.example.nativeposts.core.common.result.AppResult
import com.example.nativeposts.core.testing.coroutine.MainDispatcherRule
import com.example.nativeposts.feature.posts.domain.usecase.GetPostDetailUseCase
import com.example.nativeposts.feature.posts.presentation.FakePostRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PostDetailViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()
    private val repository = FakePostRepository()
    @Test fun `loads requested detail`() = runTest {
        val viewModel = PostDetailViewModel(1, GetPostDetailUseCase(repository))
        assertEquals(PostDetailUiState.Loading, viewModel.uiState.value)
        runCurrent()
        assertEquals(1, repository.requestedId)
        assertEquals(PostDetailUiState.Content(repository.post), viewModel.uiState.value)
    }
    @Test fun `invalid argument avoids repository access`() = runTest {
        val viewModel = PostDetailViewModel(0, GetPostDetailUseCase(repository))
        runCurrent()
        assertEquals(PostDetailUiState.Error(AppError.InvalidInput), viewModel.uiState.value)
        assertNull(repository.requestedId)
    }
    @Test fun `detail failure can be retried`() = runTest {
        repository.detailResult = AppResult.Failure(AppError.NotFound)
        val viewModel = PostDetailViewModel(1, GetPostDetailUseCase(repository))
        runCurrent()
        assertEquals(PostDetailUiState.Error(AppError.NotFound), viewModel.uiState.value)
        repository.detailResult = AppResult.Success(repository.post)
        viewModel.refresh()
        runCurrent()
        assertEquals(PostDetailUiState.Content(repository.post), viewModel.uiState.value)
    }
}
