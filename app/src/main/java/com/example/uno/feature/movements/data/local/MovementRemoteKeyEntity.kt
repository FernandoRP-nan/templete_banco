package com.example.uno.feature.movements.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movement_remote_keys")
data class MovementRemoteKeyEntity(
    @PrimaryKey val accountId: String,
    val nextPage: Int?,
    val endReached: Boolean,
    val lastUpdatedMillis: Long,
)
