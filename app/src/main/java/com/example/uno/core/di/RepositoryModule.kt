package com.example.uno.core.di

import com.example.uno.feature.auth.data.repository.AuthRepositoryImpl
import com.example.uno.feature.auth.domain.repository.AuthRepository
import com.example.uno.feature.dashboard.data.repository.DashboardRepositoryImpl
import com.example.uno.feature.dashboard.domain.repository.DashboardRepository
import com.example.uno.feature.movements.data.repository.MovementRepositoryImpl
import com.example.uno.feature.movements.domain.repository.MovementRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindDashboardRepository(impl: DashboardRepositoryImpl): DashboardRepository

    @Binds
    @Singleton
    abstract fun bindMovementRepository(impl: MovementRepositoryImpl): MovementRepository
}
