package com.example.nativeposts.feature.posts.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class PostDto(val id: Int, val userId: Int, val title: String, val body: String)
