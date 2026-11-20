package com.example.nativeposts.feature.posts.presentation.di

import com.example.nativeposts.feature.posts.domain.repository.PostRepository
import com.example.nativeposts.feature.posts.domain.usecase.GetPostDetailUseCase
import com.example.nativeposts.feature.posts.domain.usecase.GetPostsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
internal object PostsPresentationModule {
    @Provides
    fun provideGetPosts(repository: PostRepository): GetPostsUseCase = GetPostsUseCase(repository)

    @Provides
    fun provideGetPostDetail(repository: PostRepository): GetPostDetailUseCase = GetPostDetailUseCase(repository)
}
