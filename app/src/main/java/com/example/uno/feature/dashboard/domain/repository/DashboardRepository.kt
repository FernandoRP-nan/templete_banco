package com.example.uno.feature.dashboard.domain.repository

import com.example.uno.feature.dashboard.domain.model.AccountSummary

interface DashboardRepository {
    suspend fun getSummary(): Result<AccountSummary>
}
