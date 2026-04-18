package com.example.uno.feature.auth.data.remote

import com.example.uno.feature.auth.data.remote.dto.LoginRequestDto
import com.example.uno.feature.auth.data.remote.dto.RefreshTokenRequestDto
import com.example.uno.feature.auth.data.remote.dto.SessionDto
import javax.inject.Inject

class AuthRemoteDataSource @Inject constructor(
    private val authApi: AuthApi,
) {
    suspend fun login(email: String, password: String): SessionDto =
        authApi.login(LoginRequestDto(email = email, password = password))

    suspend fun refresh(refreshToken: String): SessionDto =
        authApi.refresh(RefreshTokenRequestDto(refreshToken = refreshToken))
}
