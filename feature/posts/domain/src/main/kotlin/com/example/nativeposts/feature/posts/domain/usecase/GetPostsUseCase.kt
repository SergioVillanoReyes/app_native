package com.example.nativeposts.feature.posts.domain.usecase

import com.example.nativeposts.core.common.result.AppResult
import com.example.nativeposts.feature.posts.domain.model.Post
import com.example.nativeposts.feature.posts.domain.repository.PostRepository

class GetPostsUseCase(private val repository: PostRepository) {
    suspend operator fun invoke(): AppResult<List<Post>> = repository.getPosts()
}
