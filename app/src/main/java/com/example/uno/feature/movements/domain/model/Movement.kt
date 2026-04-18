package com.example.uno.feature.movements.domain.model

data class Movement(
    val id: String,
    val accountId: String,
    val title: String,
    val description: String,
    val amount: Double,
    val balanceAfter: Double,
    val bookedAtMillis: Long,
    val type: String,
)
