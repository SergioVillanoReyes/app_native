package com.nativeauth.feature.auth.data.remote

import com.nativeauth.feature.auth.data.remote.dto.LoginRequestDto
import com.nativeauth.feature.auth.data.remote.dto.LoginResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

internal interface AuthApi {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): Response<LoginResponseDto>
}
