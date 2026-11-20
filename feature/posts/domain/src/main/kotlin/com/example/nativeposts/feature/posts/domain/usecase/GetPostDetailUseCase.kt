package com.example.nativeposts.feature.posts.domain.usecase

import com.example.nativeposts.core.common.error.AppError
import com.example.nativeposts.core.common.result.AppResult
import com.example.nativeposts.feature.posts.domain.model.Post
import com.example.nativeposts.feature.posts.domain.repository.PostRepository

class GetPostDetailUseCase(private val repository: PostRepository) {
    suspend operator fun invoke(id: Int): AppResult<Post> =
        if (id > 0) repository.getPost(id) else AppResult.Failure(AppError.InvalidInput)
}
