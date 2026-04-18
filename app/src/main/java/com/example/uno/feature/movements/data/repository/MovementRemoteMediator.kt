package com.example.uno.feature.movements.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.example.uno.core.database.BankDatabase
import com.example.uno.core.telemetry.CrashReporter
import com.example.uno.feature.movements.data.local.MovementDao
import com.example.uno.feature.movements.data.local.MovementEntity
import com.example.uno.feature.movements.data.local.MovementRemoteKeyDao
import com.example.uno.feature.movements.data.local.MovementRemoteKeyEntity
import com.example.uno.feature.movements.data.mapper.toEntity
import com.example.uno.feature.movements.data.remote.MovementRemoteDataSource
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(ExperimentalPagingApi::class)
class MovementRemoteMediator(
    private val accountId: String,
    private val database: BankDatabase,
    private val movementDao: MovementDao,
    private val remoteKeyDao: MovementRemoteKeyDao,
    private val remoteDataSource: MovementRemoteDataSource,
    private val crashReporter: CrashReporter,
) : RemoteMediator<Int, MovementEntity>() {

    override suspend fun initialize(): RemoteMediator.InitializeAction {
        val remoteKey = remoteKeyDao.getByAccountId(accountId)
            ?: return RemoteMediator.InitializeAction.LAUNCH_INITIAL_REFRESH
        val cacheAge = System.currentTimeMillis() - remoteKey.lastUpdatedMillis
        return if (cacheAge < CACHE_TIMEOUT_MS) {
            RemoteMediator.InitializeAction.SKIP_INITIAL_REFRESH
        } else {
            RemoteMediator.InitializeAction.LAUNCH_INITIAL_REFRESH
        }
    }

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, MovementEntity>,
    ): RemoteMediator.MediatorResult {
        val page = when (loadType) {
            LoadType.REFRESH -> FIRST_PAGE
            LoadType.PREPEND -> return RemoteMediator.MediatorResult.Success(endOfPaginationReached = true)
            LoadType.APPEND -> {
                val remoteKey = remoteKeyDao.getByAccountId(accountId)
                    ?: return RemoteMediator.MediatorResult.Success(endOfPaginationReached = true)
                remoteKey.nextPage ?: return RemoteMediator.MediatorResult.Success(endOfPaginationReached = true)
            }
        }

        return try {
            val response = remoteDataSource.getMovements(
                accountId = accountId,
                page = page,
                pageSize = state.config.pageSize,
            )
            database.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    movementDao.clearForAccount(accountId)
                    remoteKeyDao.clear(accountId)
                }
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
            RemoteMediator.MediatorResult.Success(endOfPaginationReached = response.nextPage == null)
        } catch (throwable: Throwable) {
            crashReporter.logHandledException("MovementRemoteMediator", throwable)
            RemoteMediator.MediatorResult.Error(throwable)
        }
    }

    private companion object {
        const val FIRST_PAGE = 1
        val CACHE_TIMEOUT_MS = TimeUnit.MINUTES.toMillis(5)
    }
}

@Singleton
class MovementRemoteMediatorFactory @Inject constructor(
    private val database: BankDatabase,
    private val movementDao: MovementDao,
    private val remoteKeyDao: MovementRemoteKeyDao,
    private val remoteDataSource: MovementRemoteDataSource,
    private val crashReporter: CrashReporter,
) {
    fun create(accountId: String): MovementRemoteMediator = MovementRemoteMediator(
        accountId = accountId,
        database = database,
        movementDao = movementDao,
        remoteKeyDao = remoteKeyDao,
        remoteDataSource = remoteDataSource,
        crashReporter = crashReporter,
    )
}
