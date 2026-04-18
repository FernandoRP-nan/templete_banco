package com.example.uno.core.security

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val SESSION_TIMEOUT_MS = 30_000L

data class AppLockState(
    val requiresUnlock: Boolean = false,
    val timeoutMillis: Long = SESSION_TIMEOUT_MS,
)

@Singleton
class AppLockManager @Inject constructor() {

    private val mutableState = MutableStateFlow(AppLockState())
    val state: StateFlow<AppLockState> = mutableState.asStateFlow()

    private var hasActiveSession: Boolean = false
    private var lastBackgroundAtMillis: Long? = null

    fun onSessionChanged(hasSession: Boolean) {
        hasActiveSession = hasSession
        if (!hasSession) {
            lastBackgroundAtMillis = null
            mutableState.value = AppLockState()
        }
    }

    fun onAppBackgrounded() {
        if (hasActiveSession) {
            lastBackgroundAtMillis = System.currentTimeMillis()
        }
    }

    fun onAppForegrounded() {
        val lastBackgroundAt = lastBackgroundAtMillis ?: return
        val stayedAwayTooLong = System.currentTimeMillis() - lastBackgroundAt >= SESSION_TIMEOUT_MS
        if (hasActiveSession && stayedAwayTooLong) {
            mutableState.update { it.copy(requiresUnlock = true) }
        }
    }

    fun onUnlockSucceeded() {
        lastBackgroundAtMillis = null
        mutableState.update { it.copy(requiresUnlock = false) }
    }
}
