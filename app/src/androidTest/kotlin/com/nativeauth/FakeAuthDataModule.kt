package com.nativeauth

import com.nativeauth.feature.auth.data.di.AuthDataModule
import com.nativeauth.feature.auth.domain.model.RegisterResult
import com.nativeauth.feature.auth.domain.model.RegisteredUser
import kotlinx.coroutines.CompletableDeferred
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
    @Volatile var loginGate: CompletableDeferred<Unit>? = null

    val registerCalls: AtomicInteger = AtomicInteger()
    @Volatile var registerResult: RegisterResult = defaultRegisterResult()
    @Volatile var registerGate: CompletableDeferred<Unit>? = null
    @Volatile var registerInput: List<String>? = null

    private fun defaultRegisterResult(): RegisterResult = RegisterResult.Success(
        RegisteredUser("c41ab378-035c-4f25-a383-62687ecdc493", "demo", "demo@example.test"),
    )

    fun reset() {
        calls.set(0)
        result = LoginResult.Success
        loginGate = null
        registerCalls.set(0)
        registerResult = defaultRegisterResult()
        registerGate = null
        registerInput = null
    }

    override suspend fun register(username: String, email: String, password: String): RegisterResult {
        registerCalls.incrementAndGet()
        registerInput = listOf(username, email, password)
        registerGate?.await()
        return registerResult
    }

    override suspend fun login(usernameOrEmail: String, password: String): LoginResult {
        calls.incrementAndGet()
        loginGate?.await()
        return result
    }
}
