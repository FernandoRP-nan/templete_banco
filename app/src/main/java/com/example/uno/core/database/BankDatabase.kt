package com.example.uno.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.uno.feature.movements.data.local.MovementDao
import com.example.uno.feature.movements.data.local.MovementEntity
import com.example.uno.feature.movements.data.local.MovementRemoteKeyDao
import com.example.uno.feature.movements.data.local.MovementRemoteKeyEntity

@Database(
    entities = [MovementEntity::class, MovementRemoteKeyEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class BankDatabase : RoomDatabase() {
    abstract fun movementDao(): MovementDao
    abstract fun movementRemoteKeyDao(): MovementRemoteKeyDao
}
