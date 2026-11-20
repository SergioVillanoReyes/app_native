package com.example.nativeposts.feature.posts.domain.repository

import com.example.nativeposts.core.common.result.AppResult
import com.example.nativeposts.feature.posts.domain.model.Post

interface PostRepository {
    suspend fun getPosts(): AppResult<List<Post>>
    suspend fun getPost(id: Int): AppResult<Post>
}
