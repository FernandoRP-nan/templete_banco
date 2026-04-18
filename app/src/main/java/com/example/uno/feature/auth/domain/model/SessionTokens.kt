package com.example.uno.feature.auth.domain.model

data class SessionTokens(
    val accessToken: String,
    val refreshToken: String,
    val userName: String,
    val expiresAtMillis: Long,
) {
    val isExpired: Boolean
        get() = System.currentTimeMillis() >= expiresAtMillis
}
