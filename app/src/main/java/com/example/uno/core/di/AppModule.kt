package com.example.uno.core.di

import com.example.uno.core.telemetry.CrashReporter
import com.example.uno.core.telemetry.LogcatCrashReporter
import com.example.uno.core.telemetry.LogcatPerformanceTracker
import com.example.uno.core.telemetry.PerformanceTracker
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    // @Singleton en Hilt significa "una sola instancia compartida en toda la app".
    @Binds
    @Singleton
    abstract fun bindCrashReporter(impl: LogcatCrashReporter): CrashReporter

    @Binds
    @Singleton
    abstract fun bindPerformanceTracker(impl: LogcatPerformanceTracker): PerformanceTracker
}
