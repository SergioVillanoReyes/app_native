package com.example.nativeposts.feature.posts.presentation.list

import app.cash.turbine.test
import com.example.nativeposts.core.common.error.AppError
import com.example.nativeposts.core.common.result.AppResult
import com.example.nativeposts.core.testing.coroutine.MainDispatcherRule
import com.example.nativeposts.feature.posts.domain.model.Post
import com.example.nativeposts.feature.posts.domain.usecase.GetPostsUseCase
import com.example.nativeposts.feature.posts.presentation.FakePostRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PostsViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()
    private val repository = FakePostRepository()
    @Test fun `loads posts on creation`() = runTest {
        val viewModel = PostsViewModel(GetPostsUseCase(repository))
        viewModel.uiState.test {
            assertEquals(PostsUiState.Loading, awaitItem())
            runCurrent()
            assertEquals(PostsUiState.Content(listOf(repository.post)), awaitItem())
        }
    }
    @Test fun `empty response produces empty state`() = runTest {
        repository.listResult = AppResult.Success(emptyList())
        val viewModel = PostsViewModel(GetPostsUseCase(repository))
        runCurrent()
        assertEquals(PostsUiState.Empty, viewModel.uiState.value)
    }
    @Test fun `failure exposes typed error`() = runTest {
        repository.listResult = AppResult.Failure(AppError.NetworkUnavailable)
        val viewModel = PostsViewModel(GetPostsUseCase(repository))
        runCurrent()
        assertEquals(PostsUiState.Error(AppError.NetworkUnavailable), viewModel.uiState.value)
    }
    @Test fun `retry clears error and loads content`() = runTest {
        repository.listResult = AppResult.Failure(AppError.Timeout)
        val viewModel = PostsViewModel(GetPostsUseCase(repository))
        runCurrent()
        val response = CompletableDeferred<AppResult<List<Post>>>()
        repository.loadPosts = { response.await() }
        viewModel.refresh()
        runCurrent()
        assertEquals(PostsUiState.Loading, viewModel.uiState.value)
        response.complete(AppResult.Success(listOf(repository.post)))
        runCurrent()
        assertEquals(PostsUiState.Content(listOf(repository.post)), viewModel.uiState.value)
    }
    @Test fun `refresh cancels previous request to prevent stale results`() = runTest {
        var cancelled = false
        repository.loadPosts = {
            try { awaitCancellation() } finally { cancelled = true }
        }
        val viewModel = PostsViewModel(GetPostsUseCase(repository))
        runCurrent()
        repository.loadPosts = { AppResult.Success(listOf(repository.post)) }
        viewModel.refresh()
        runCurrent()
        assertTrue(cancelled)
        assertEquals(PostsUiState.Content(listOf(repository.post)), viewModel.uiState.value)
    }
}
