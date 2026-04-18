package com.example.uno.feature.auth.data.repository

import com.example.uno.core.security.SecureSessionLocalDataSource
import com.example.uno.core.security.AppLockManager
import com.example.uno.core.security.SessionStateHolder
import com.example.uno.core.telemetry.CrashReporter
import com.example.uno.feature.auth.data.mapper.toDomain
import com.example.uno.feature.auth.data.remote.AuthRemoteDataSource
import com.example.uno.feature.auth.domain.model.SessionTokens
import com.example.uno.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.StateFlow

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val remoteDataSource: AuthRemoteDataSource,
    private val localDataSource: SecureSessionLocalDataSource,
    private val sessionStateHolder: SessionStateHolder,
    private val appLockManager: AppLockManager,
    private val crashReporter: CrashReporter,
) : AuthRepository {

    override val sessionFlow: StateFlow<SessionTokens?> = sessionStateHolder.sessionFlow

    override suspend fun bootstrap(): SessionTokens? {
        val storedSession = localDataSource.load()
        sessionStateHolder.update(storedSession)
        appLockManager.onSessionChanged(storedSession != null)
        return storedSession
    }

    override suspend fun login(email: String, password: String): Result<Unit> = runCatching {
        val session = remoteDataSource.login(email, password).toDomain()
        localDataSource.save(session)
        sessionStateHolder.update(session)
        appLockManager.onSessionChanged(true)
    }.mapCatching { Unit }
        .onFailure { crashReporter.logHandledException("AuthLogin", it) }

    override suspend fun refreshSession(refreshToken: String): Result<SessionTokens> = runCatching {
        val session = remoteDataSource.refresh(refreshToken).toDomain()
        localDataSource.save(session)
        sessionStateHolder.update(session)
        appLockManager.onSessionChanged(true)
        session
    }.onFailure { crashReporter.logHandledException("AuthRefresh", it) }

    override suspend fun logout() {
        localDataSource.clear()
        sessionStateHolder.clear()
        appLockManager.onSessionChanged(false)
    }
}
