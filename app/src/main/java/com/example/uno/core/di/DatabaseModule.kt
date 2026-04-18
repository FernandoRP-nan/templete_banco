package com.example.uno.core.di

import android.content.Context
import androidx.room.Room
import com.example.uno.core.database.BankDatabase
import com.example.uno.feature.movements.data.local.MovementDao
import com.example.uno.feature.movements.data.local.MovementRemoteKeyDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): BankDatabase =
        Room.databaseBuilder(context, BankDatabase::class.java, "uno_bank.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideMovementDao(database: BankDatabase): MovementDao = database.movementDao()

    @Provides
    fun provideMovementRemoteKeyDao(database: BankDatabase): MovementRemoteKeyDao =
        database.movementRemoteKeyDao()
}
