package com.example.uno.feature.dashboard.data.mapper

import com.example.uno.feature.dashboard.data.remote.dto.AccountSummaryDto
import com.example.uno.feature.dashboard.domain.model.AccountSummary

fun AccountSummaryDto.toDomain(): AccountSummary = AccountSummary(
    accountId = accountId,
    accountAlias = accountAlias,
    availableBalance = availableBalance,
    currentBalance = currentBalance,
    monthIncome = monthIncome,
    monthExpenses = monthExpenses,
    lastSyncMillis = lastSyncMillis,
)
