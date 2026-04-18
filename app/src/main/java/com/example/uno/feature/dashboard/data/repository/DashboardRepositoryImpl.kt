package com.example.uno.feature.dashboard.data.repository

import com.example.uno.core.telemetry.CrashReporter
import com.example.uno.feature.dashboard.data.mapper.toDomain
import com.example.uno.feature.dashboard.data.remote.DashboardApi
import com.example.uno.feature.dashboard.domain.model.AccountSummary
import com.example.uno.feature.dashboard.domain.repository.DashboardRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DashboardRepositoryImpl @Inject constructor(
    private val dashboardApi: DashboardApi,
    private val crashReporter: CrashReporter,
) : DashboardRepository {

    override suspend fun getSummary(): Result<AccountSummary> = runCatching {
        dashboardApi.getSummary().toDomain()
    }.onFailure { crashReporter.logHandledException("DashboardSummary", it) }
}
