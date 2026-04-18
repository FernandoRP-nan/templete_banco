package com.example.uno.core.telemetry

import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton

interface CrashReporter {
    fun logHandledException(tag: String, throwable: Throwable)
}

@Singleton
class LogcatCrashReporter @Inject constructor() : CrashReporter {
    override fun logHandledException(tag: String, throwable: Throwable) {
        Log.e("UnoBank-$tag", throwable.message, throwable)
    }
}
