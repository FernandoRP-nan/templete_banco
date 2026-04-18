package com.example.uno.feature.movements.domain.repository

import androidx.paging.PagingData
import com.example.uno.feature.movements.domain.model.Movement
import kotlinx.coroutines.flow.Flow

interface MovementRepository {
    fun pagedMovements(accountId: String): Flow<PagingData<Movement>>
    fun observeMovement(movementId: String): Flow<Movement?>
    suspend fun refresh(accountId: String): Result<Unit>
}
