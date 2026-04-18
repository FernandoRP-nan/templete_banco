package com.example.uno.feature.dashboard.domain.model

data class AccountSummary(
    val accountId: String,
    val accountAlias: String,
    val availableBalance: Double,
    val currentBalance: Double,
    val monthIncome: Double,
    val monthExpenses: Double,
    val lastSyncMillis: Long,
)
