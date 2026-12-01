package com.nativeauth.feature.auth.data.di

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.preferencesDataStoreFile
import com.nativeauth.core.common.coroutine.DispatcherProvider
import com.nativeauth.feature.auth.data.local.AndroidKeystoreTokenCipher
import com.nativeauth.feature.auth.data.local.AuthTokenStore
import com.nativeauth.feature.auth.data.local.DataStoreAuthTokenStore
import com.nativeauth.feature.auth.data.remote.AuthApi
import com.nativeauth.feature.auth.data.repository.DefaultAuthRepository
import com.nativeauth.feature.auth.domain.repository.AuthRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
object AuthDataModule {
    @Provides
    @Singleton
    internal fun provideAuthApi(retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)

    @Provides
    @Singleton
    internal fun provideTokenStore(
        @ApplicationContext context: Context,
        json: Json,
        dispatchers: DispatcherProvider,
    ): AuthTokenStore = DataStoreAuthTokenStore(
        dataStore = PreferenceDataStoreFactory.create(
            scope = CoroutineScope(SupervisorJob() + dispatchers.io),
            produceFile = { context.preferencesDataStoreFile("auth_tokens") },
        ),
        cipher = AndroidKeystoreTokenCipher(),
        json = json,
        dispatchers = dispatchers,
    )

    @Provides
    @Singleton
    internal fun provideAuthRepository(api: AuthApi, store: AuthTokenStore, json: Json): AuthRepository =
        DefaultAuthRepository(api, store, json)
}
