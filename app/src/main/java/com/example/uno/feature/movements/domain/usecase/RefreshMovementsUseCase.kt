package com.example.uno.feature.movements.domain.usecase

import com.example.uno.core.common.DemoConfig
import com.example.uno.feature.movements.domain.repository.MovementRepository
import javax.inject.Inject

class RefreshMovementsUseCase @Inject constructor(
    private val repository: MovementRepository,
) {
    suspend operator fun invoke(accountId: String = DemoConfig.accountId): Result<Unit> =
        repository.refresh(accountId)
}
