package com.nativeauth.feature.auth.presentation.di

import com.nativeauth.feature.auth.domain.repository.AuthRepository
import com.nativeauth.feature.auth.domain.usecase.RegisterUseCase
import com.nativeauth.feature.auth.domain.usecase.LoginUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
internal object AuthPresentationModule {
    @Provides
    fun provideRegisterUseCase(repository: AuthRepository): RegisterUseCase = RegisterUseCase(repository)

    @Provides
    fun provideLoginUseCase(repository: AuthRepository): LoginUseCase = LoginUseCase(repository)
}
