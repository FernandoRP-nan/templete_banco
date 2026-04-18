package com.example.uno.feature.auth.domain.repository

import com.example.uno.feature.auth.domain.model.SessionTokens
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val sessionFlow: StateFlow<SessionTokens?>

    suspend fun bootstrap(): SessionTokens?
    suspend fun login(email: String, password: String): Result<Unit>
    suspend fun refreshSession(refreshToken: String): Result<SessionTokens>
    suspend fun logout()
}
