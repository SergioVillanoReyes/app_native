package com.example.nativeposts.feature.posts.presentation

import com.example.nativeposts.core.common.result.AppResult
import com.example.nativeposts.feature.posts.domain.model.Post
import com.example.nativeposts.feature.posts.domain.repository.PostRepository

internal class FakePostRepository : PostRepository {
    val post = Post(1, 7, "Title", "Body")
    var listResult: AppResult<List<Post>> = AppResult.Success(listOf(post))
    var detailResult: AppResult<Post> = AppResult.Success(post)
    var loadPosts: suspend () -> AppResult<List<Post>> = { listResult }
    var requestedId: Int? = null
    override suspend fun getPosts() = loadPosts()
    override suspend fun getPost(id: Int): AppResult<Post> {
        requestedId = id
        return detailResult
    }
}
