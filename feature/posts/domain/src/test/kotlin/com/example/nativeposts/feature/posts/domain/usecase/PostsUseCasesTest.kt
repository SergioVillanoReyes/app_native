package com.example.nativeposts.feature.posts.domain.usecase

import com.example.nativeposts.core.common.error.AppError
import com.example.nativeposts.core.common.result.AppResult
import com.example.nativeposts.feature.posts.domain.model.Post
import com.example.nativeposts.feature.posts.domain.repository.PostRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class PostsUseCasesTest {
    private val post = Post(1, 7, "Title", "Body")
    private var requestedId: Int? = null
    private var listResult: AppResult<List<Post>> = AppResult.Success(listOf(post))
    private val repository = object : PostRepository {
        override suspend fun getPosts() = listResult
        override suspend fun getPost(id: Int): AppResult<Post> {
            requestedId = id
            return AppResult.Success(post)
        }
    }
    @Test fun `list returns repository content`() = runTest {
        assertEquals(AppResult.Success(listOf(post)), GetPostsUseCase(repository)())
    }
    @Test fun `list propagates failure`() = runTest {
        listResult = AppResult.Failure(AppError.Timeout)
        assertEquals(listResult, GetPostsUseCase(repository)())
    }
    @Test fun `list supports empty content`() = runTest {
        listResult = AppResult.Success(emptyList())
        assertEquals(listResult, GetPostsUseCase(repository)())
    }
    @Test fun `detail forwards valid ID`() = runTest {
        assertEquals(AppResult.Success(post), GetPostDetailUseCase(repository)(1))
        assertEquals(1, requestedId)
    }
    @Test fun `detail rejects nonpositive IDs without accessing repository`() = runTest {
        for (id in listOf(0, -1)) {
            assertEquals(AppResult.Failure(AppError.InvalidInput), GetPostDetailUseCase(repository)(id))
            assertNull(requestedId)
        }
    }
}
