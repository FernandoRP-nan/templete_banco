package com.example.uno.feature.auth.domain.usecase

import com.example.uno.feature.auth.domain.model.SessionTokens
import com.example.uno.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class BootstrapSessionUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(): SessionTokens? = repository.bootstrap()
}
