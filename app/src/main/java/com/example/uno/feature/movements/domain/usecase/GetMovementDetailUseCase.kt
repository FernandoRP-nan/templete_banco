package com.example.uno.feature.movements.domain.usecase

import com.example.uno.feature.movements.domain.model.Movement
import com.example.uno.feature.movements.domain.repository.MovementRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetMovementDetailUseCase @Inject constructor(
    private val repository: MovementRepository,
) {
    operator fun invoke(movementId: String): Flow<Movement?> = repository.observeMovement(movementId)
}
