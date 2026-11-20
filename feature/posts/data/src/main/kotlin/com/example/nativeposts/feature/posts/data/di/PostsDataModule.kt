package com.example.nativeposts.feature.posts.data.di

import com.example.nativeposts.feature.posts.data.remote.PostApi
import com.example.nativeposts.feature.posts.data.repository.PostRepositoryImpl
import com.example.nativeposts.feature.posts.domain.repository.PostRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class PostsDataModule {
    @Binds
    @Singleton
    internal abstract fun bindPostRepository(implementation: PostRepositoryImpl): PostRepository

    companion object {
        @Provides
        @Singleton
        internal fun providePostApi(retrofit: Retrofit): PostApi = retrofit.create(PostApi::class.java)
    }
}
