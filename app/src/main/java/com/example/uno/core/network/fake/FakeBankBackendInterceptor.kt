package com.example.uno.core.network.fake

import com.google.gson.Gson
import javax.inject.Inject
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer

class FakeBankBackendInterceptor @Inject constructor(
    private val fakeBankEngine: FakeBankEngine,
    private val gson: Gson,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath
        val method = request.method
        val token = request.header("Authorization")

        val result = when {
            method == "POST" && path == "/auth/login" ->
                fakeBankEngine.handleLogin(request.body.readBodyAsString())

            method == "POST" && path == "/auth/refresh" ->
                fakeBankEngine.handleRefresh(request.body.readBodyAsString())

            method == "GET" && path == "/accounts/summary" ->
                fakeBankEngine.handleSummary(token)

            method == "GET" && path == "/accounts/${com.example.uno.core.common.DemoConfig.accountId}/movements" ->
                fakeBankEngine.handleMovements(request.url, token)

            else -> null
        }

        if (result == null) {
            return chain.proceed(request)
        }

        val body = gson.toJson(result.body).toResponseBody("application/json".toMediaType())
        return Response.Builder()
            .code(result.code)
            .message(if (result.code in 200..299) "OK" else "Error")
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .body(body)
            .build()
    }

    private fun okhttp3.RequestBody?.readBodyAsString(): String {
        if (this == null) return ""
        val buffer = Buffer()
        writeTo(buffer)
        return buffer.readUtf8()
    }
}
