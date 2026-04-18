package com.example.uno.feature.movements.data.local

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MovementDao {

    @Query("SELECT * FROM movements WHERE accountId = :accountId ORDER BY bookedAtMillis DESC")
    fun pagingSource(accountId: String): PagingSource<Int, MovementEntity>

    @Query("SELECT * FROM movements WHERE id = :movementId LIMIT 1")
    fun observeById(movementId: String): Flow<MovementEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<MovementEntity>)

    @Query("DELETE FROM movements WHERE accountId = :accountId")
    suspend fun clearForAccount(accountId: String)
}
