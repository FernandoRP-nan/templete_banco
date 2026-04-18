package com.example.uno.feature.movements.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import androidx.room.withTransaction
import com.example.uno.core.database.BankDatabase
import com.example.uno.core.telemetry.CrashReporter
import com.example.uno.feature.movements.data.local.MovementDao
import com.example.uno.feature.movements.data.local.MovementRemoteKeyDao
import com.example.uno.feature.movements.data.local.MovementRemoteKeyEntity
import com.example.uno.feature.movements.data.mapper.toDomain
import com.example.uno.feature.movements.data.mapper.toEntity
import com.example.uno.feature.movements.data.remote.MovementRemoteDataSource
import com.example.uno.feature.movements.domain.model.Movement
import com.example.uno.feature.movements.domain.repository.MovementRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class MovementRepositoryImpl @Inject constructor(
    private val database: BankDatabase,
    private val movementDao: MovementDao,
    private val remoteKeyDao: MovementRemoteKeyDao,
    private val remoteDataSource: MovementRemoteDataSource,
    private val remoteMediatorFactory: MovementRemoteMediatorFactory,
    private val crashReporter: CrashReporter,
) : MovementRepository {

    @OptIn(ExperimentalPagingApi::class)
    override fun pagedMovements(accountId: String): Flow<PagingData<Movement>> = Pager(
        config = PagingConfig(pageSize = PAGE_SIZE, enablePlaceholders = false),
        remoteMediator = remoteMediatorFactory.create(accountId),
        pagingSourceFactory = { movementDao.pagingSource(accountId) },
    ).flow.map { pagingData -> pagingData.map { it.toDomain() } }

    override fun observeMovement(movementId: String): Flow<Movement?> =
        movementDao.observeById(movementId).map { entity -> entity?.toDomain() }

    override suspend fun refresh(accountId: String): Result<Unit> = runCatching {
        val response = remoteDataSource.getMovements(accountId = accountId, page = 1, pageSize = PAGE_SIZE)
        database.withTransaction {
            movementDao.clearForAccount(accountId)
            remoteKeyDao.clear(accountId)
            movementDao.upsertAll(response.items.map { it.toEntity() })
            remoteKeyDao.upsert(
                MovementRemoteKeyEntity(
                    accountId = accountId,
                    nextPage = response.nextPage,
                    endReached = response.nextPage == null,
                    lastUpdatedMillis = System.currentTimeMillis(),
                ),
            )
        }
    }.mapCatching { Unit }
        .onFailure { crashReporter.logHandledException("MovementRefresh", it) }

    private companion object {
        const val PAGE_SIZE = 20
    }
}
