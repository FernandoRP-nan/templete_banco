package com.example.uno.feature.auth.data.mapper

import com.example.uno.feature.auth.data.remote.dto.SessionDto
import com.example.uno.feature.auth.domain.model.SessionTokens

fun SessionDto.toDomain(): SessionTokens = SessionTokens(
    accessToken = accessToken,
    refreshToken = refreshToken,
    userName = userName,
    expiresAtMillis = expiresAtMillis,
)
