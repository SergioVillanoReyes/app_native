package com.example.nativeposts.feature.posts.data.mapper

import com.example.nativeposts.feature.posts.data.remote.dto.PostDto
import com.example.nativeposts.feature.posts.domain.model.Post

internal fun PostDto.toDomain(): Post = Post(id = id, userId = userId, title = title, body = body)
