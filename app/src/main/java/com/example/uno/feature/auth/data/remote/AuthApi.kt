package com.example.uno.feature.auth.data.remote

import com.example.uno.feature.auth.data.remote.dto.LoginRequestDto
import com.example.uno.feature.auth.data.remote.dto.RefreshTokenRequestDto
import com.example.uno.feature.auth.data.remote.dto.SessionDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): SessionDto

    @POST("auth/refresh")
    suspend fun refresh(@Body request: RefreshTokenRequestDto): SessionDto
}
