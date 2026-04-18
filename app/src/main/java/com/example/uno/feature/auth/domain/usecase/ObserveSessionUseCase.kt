package com.example.uno.feature.auth.domain.usecase

import com.example.uno.feature.auth.domain.model.SessionTokens
import com.example.uno.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow

class ObserveSessionUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    operator fun invoke(): StateFlow<SessionTokens?> = repository.sessionFlow
}
