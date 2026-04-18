package com.example.uno.feature.movements.domain.usecase

import androidx.paging.PagingData
import com.example.uno.core.common.DemoConfig
import com.example.uno.feature.movements.domain.model.Movement
import com.example.uno.feature.movements.domain.repository.MovementRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetPagedMovementsUseCase @Inject constructor(
    private val repository: MovementRepository,
) {
    operator fun invoke(accountId: String = DemoConfig.accountId): Flow<PagingData<Movement>> =
        repository.pagedMovements(accountId)
}
