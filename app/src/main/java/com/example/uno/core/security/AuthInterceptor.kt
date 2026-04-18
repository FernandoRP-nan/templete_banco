package com.example.uno.core.security

import javax.inject.Inject
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor @Inject constructor(
    private val sessionStateHolder: SessionStateHolder,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val encodedPath = request.url.encodedPath
        val session = sessionStateHolder.currentSession()

        if (encodedPath.startsWith("/auth") || session == null) {
            return chain.proceed(request)
        }

        // Interceptor de OkHttp: modifica todas las requests salientes antes de enviarlas.
        val authenticatedRequest = request.newBuilder()
            .header("Authorization", "Bearer ${session.accessToken}")
            .build()
        return chain.proceed(authenticatedRequest)
    }
}
