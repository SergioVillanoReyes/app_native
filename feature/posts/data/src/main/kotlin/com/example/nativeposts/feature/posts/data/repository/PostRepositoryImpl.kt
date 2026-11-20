package com.example.nativeposts.feature.posts.data.repository

import com.example.nativeposts.core.common.coroutine.DispatcherProvider
import com.example.nativeposts.core.common.result.AppResult
import com.example.nativeposts.feature.posts.domain.model.Post
import com.example.nativeposts.core.network.error.networkResult
import com.example.nativeposts.feature.posts.data.mapper.toDomain
import com.example.nativeposts.feature.posts.data.remote.PostApi
import com.example.nativeposts.feature.posts.domain.repository.PostRepository
import javax.inject.Inject
import kotlinx.coroutines.withContext

internal class PostRepositoryImpl @Inject constructor(
    private val api: PostApi,
    private val dispatchers: DispatcherProvider,
) : PostRepository {
    override suspend fun getPosts(): AppResult<List<Post>> = withContext(dispatchers.io) {
        networkResult { api.getPosts().map { it.toDomain() } }
    }

    override suspend fun getPost(id: Int): AppResult<Post> = withContext(dispatchers.io) {
        networkResult { api.getPost(id).toDomain() }
    }
}
