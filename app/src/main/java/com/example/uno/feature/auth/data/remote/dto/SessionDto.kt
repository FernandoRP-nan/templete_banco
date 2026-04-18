package com.example.uno.feature.auth.data.remote.dto

data class SessionDto(
    val accessToken: String,
    val refreshToken: String,
    val userName: String,
    val expiresAtMillis: Long,
)
