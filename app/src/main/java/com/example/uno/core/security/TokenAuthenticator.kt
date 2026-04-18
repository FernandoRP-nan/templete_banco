package com.example.uno.core.security

import com.example.uno.core.telemetry.CrashReporter
import com.example.uno.feature.auth.data.mapper.toDomain
import com.example.uno.feature.auth.data.remote.AuthApi
import com.example.uno.feature.auth.data.remote.dto.RefreshTokenRequestDto
import javax.inject.Inject
import javax.inject.Named
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator @Inject constructor(
    @Named("refreshApi") private val refreshApi: AuthApi,
    private val localDataSource: SecureSessionLocalDataSource,
    private val sessionStateHolder: SessionStateHolder,
    private val crashReporter: CrashReporter,
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        // Authenticator se ejecuta cuando el servidor responde 401.
        if (response.request.url.encodedPath.endsWith("/auth/refresh")) return null
        if (responseCount(response) >= 2) return null

        val currentSession = sessionStateHolder.currentSession() ?: return null

        return runCatching {
            // Aqui simulamos el flujo bancario comun: refresh token -> nuevo access token.
            val refreshedSession = runBlocking {
                refreshApi.refresh(RefreshTokenRequestDto(currentSession.refreshToken)).toDomain()
            }
            runBlocking { localDataSource.save(refreshedSession) }
            sessionStateHolder.update(refreshedSession)

            response.request.newBuilder()
                .header("Authorization", "Bearer ${refreshedSession.accessToken}")
                .build()
        }.getOrElse {
            crashReporter.logHandledException("TokenAuthenticator", it)
            runBlocking { localDataSource.clear() }
            sessionStateHolder.clear()
            null
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var priorResponse = response.priorResponse
        while (priorResponse != null) {
            count++
            priorResponse = priorResponse.priorResponse
        }
        return count
    }
}
