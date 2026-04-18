package com.example.uno.core.telemetry

import android.os.SystemClock
import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton

interface PerformanceTracker {
    fun start(traceName: String): Long
    fun stop(traceName: String, startedAt: Long)
}

@Singleton
class LogcatPerformanceTracker @Inject constructor() : PerformanceTracker {
    override fun start(traceName: String): Long = SystemClock.elapsedRealtime()

    override fun stop(traceName: String, startedAt: Long) {
        val duration = SystemClock.elapsedRealtime() - startedAt
        Log.d("UnoBankPerf", "$traceName took ${duration}ms")
    }
}
