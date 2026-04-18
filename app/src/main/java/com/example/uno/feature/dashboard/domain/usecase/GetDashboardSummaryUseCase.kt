package com.example.uno.feature.dashboard.domain.usecase

import com.example.uno.feature.dashboard.domain.model.AccountSummary
import com.example.uno.feature.dashboard.domain.repository.DashboardRepository
import javax.inject.Inject

class GetDashboardSummaryUseCase @Inject constructor(
    private val repository: DashboardRepository,
) {
    suspend operator fun invoke(): Result<AccountSummary> = repository.getSummary()
}
