package com.example.uno.feature.dashboard.data.remote.dto

data class AccountSummaryDto(
    val accountId: String,
    val accountAlias: String,
    val availableBalance: Double,
    val currentBalance: Double,
    val monthIncome: Double,
    val monthExpenses: Double,
    val lastSyncMillis: Long,
)
