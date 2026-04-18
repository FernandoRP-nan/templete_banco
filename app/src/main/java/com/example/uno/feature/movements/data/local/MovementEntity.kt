package com.example.uno.feature.movements.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movements")
data class MovementEntity(
    @PrimaryKey val id: String,
    val accountId: String,
    val title: String,
    val description: String,
    val amount: Double,
    val balanceAfter: Double,
    val bookedAtMillis: Long,
    val type: String,
)
