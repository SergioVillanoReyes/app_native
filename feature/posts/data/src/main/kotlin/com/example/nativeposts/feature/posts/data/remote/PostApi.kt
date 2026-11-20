package com.example.nativeposts.feature.posts.data.remote

import com.example.nativeposts.feature.posts.data.remote.dto.PostDto
import retrofit2.http.GET
import retrofit2.http.Path

internal interface PostApi {
    @GET("posts")
    suspend fun getPosts(): List<PostDto>

    @GET("posts/{id}")
    suspend fun getPost(@Path("id") id: Int): PostDto
}
