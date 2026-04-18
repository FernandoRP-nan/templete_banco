package com.example.uno.feature.movements.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface MovementRemoteKeyDao {

    @Query("SELECT * FROM movement_remote_keys WHERE accountId = :accountId LIMIT 1")
    suspend fun getByAccountId(accountId: String): MovementRemoteKeyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: MovementRemoteKeyEntity)

    @Query("DELETE FROM movement_remote_keys WHERE accountId = :accountId")
    suspend fun clear(accountId: String)
}
