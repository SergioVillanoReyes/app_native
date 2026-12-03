package com.nativeauth.feature.auth.data.remote

import com.nativeauth.feature.auth.data.remote.dto.LoginRequestDto
import com.nativeauth.feature.auth.data.remote.dto.LoginResponseDto
import com.nativeauth.feature.auth.data.remote.dto.RegisterRequestDto
import com.nativeauth.feature.auth.data.remote.dto.RegisterResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

internal interface AuthApi {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequestDto): Response<RegisterResponseDto>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): Response<LoginResponseDto>
}
