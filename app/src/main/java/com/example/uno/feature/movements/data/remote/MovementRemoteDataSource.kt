package com.example.uno.feature.movements.data.remote

import com.example.uno.feature.movements.data.remote.dto.MovementPageDto
import javax.inject.Inject

class MovementRemoteDataSource @Inject constructor(
    private val movementApi: MovementApi,
) {
    suspend fun getMovements(accountId: String, page: Int, pageSize: Int): MovementPageDto =
        movementApi.getMovements(accountId = accountId, page = page, pageSize = pageSize)
}
