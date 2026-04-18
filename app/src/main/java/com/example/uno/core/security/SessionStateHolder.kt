package com.example.uno.core.security

import com.example.uno.feature.auth.domain.model.SessionTokens
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class SessionStateHolder @Inject constructor() {
    private val mutableSessionFlow = MutableStateFlow<SessionTokens?>(null)
    val sessionFlow: StateFlow<SessionTokens?> = mutableSessionFlow.asStateFlow()

    // Mantiene la sesion viva en memoria para no leer disco en cada request.
    fun currentSession(): SessionTokens? = mutableSessionFlow.value

    fun update(session: SessionTokens?) {
        mutableSessionFlow.value = session
    }

    fun clear() {
        mutableSessionFlow.value = null
    }
}
