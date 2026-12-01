package com.nativeauth

import com.nativeauth.feature.auth.data.di.AuthDataModule
import com.nativeauth.feature.auth.domain.model.LoginResult
import com.nativeauth.feature.auth.domain.repository.AuthRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Singleton

@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [AuthDataModule::class])
object FakeAuthDataModule {
    @Provides
    @Singleton
    fun provideRepository(): AuthRepository = FakeAuthRepository
}

object FakeAuthRepository : AuthRepository {
    val calls: AtomicInteger = AtomicInteger()
    @Volatile var result: LoginResult = LoginResult.Success

    fun reset() { calls.set(0); result = LoginResult.Success }

    override suspend fun login(usernameOrEmail: String, password: String): LoginResult {
        calls.incrementAndGet()
        return result
    }
}
