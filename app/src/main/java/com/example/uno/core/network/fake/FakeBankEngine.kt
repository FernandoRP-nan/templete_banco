package com.example.uno.core.network.fake

import com.example.uno.core.common.DemoConfig
import com.example.uno.feature.auth.data.remote.dto.LoginRequestDto
import com.example.uno.feature.auth.data.remote.dto.RefreshTokenRequestDto
import com.example.uno.feature.auth.data.remote.dto.SessionDto
import com.example.uno.feature.dashboard.data.remote.dto.AccountSummaryDto
import com.example.uno.feature.movements.data.remote.dto.MovementDto
import com.example.uno.feature.movements.data.remote.dto.MovementPageDto
import com.google.gson.Gson
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import okhttp3.HttpUrl

@Singleton
class FakeBankEngine @Inject constructor(
    private val gson: Gson,
) {

    private val movements: List<MovementDto> = buildMovements()
    private val userName = "Marco Demo"

    @Volatile
    private var currentAccessToken: String? = null

    @Volatile
    private var currentRefreshToken: String? = null

    @Volatile
    private var accessTokenExpiryMillis: Long = 0L

    fun handleLogin(rawBody: String): FakeBackendResult {
        val request = gson.fromJson(rawBody, LoginRequestDto::class.java)
        if (request.email != DemoConfig.demoEmail || request.password != DemoConfig.demoPassword) {
            return FakeBackendResult(
                code = 401,
                body = mapOf("message" to "Credenciales invalidas para el entorno demo."),
            )
        }

        return FakeBackendResult(
            code = 200,
            body = issueSession(),
        )
    }

    fun handleRefresh(rawBody: String): FakeBackendResult {
        val request = gson.fromJson(rawBody, RefreshTokenRequestDto::class.java)
        if (request.refreshToken != currentRefreshToken) {
            return FakeBackendResult(
                code = 401,
                body = mapOf("message" to "Refresh token invalido."),
            )
        }

        return FakeBackendResult(
            code = 200,
            body = issueSession(),
        )
    }

    fun handleSummary(token: String?): FakeBackendResult {
        if (!isAuthorized(token)) return unauthorized()

        return FakeBackendResult(
            code = 200,
            body = AccountSummaryDto(
                accountId = DemoConfig.accountId,
                accountAlias = "Cuenta principal",
                availableBalance = 25430.18,
                currentBalance = 25890.18,
                monthIncome = 38200.0,
                monthExpenses = 12769.82,
                lastSyncMillis = System.currentTimeMillis(),
            ),
        )
    }

    fun handleMovements(url: HttpUrl, token: String?): FakeBackendResult {
        if (!isAuthorized(token)) return unauthorized()

        val page = url.queryParameter("page")?.toIntOrNull() ?: 1
        val pageSize = url.queryParameter("pageSize")?.toIntOrNull() ?: 20
        val fromIndex = ((page - 1) * pageSize).coerceAtMost(movements.size)
        val toIndex = (fromIndex + pageSize).coerceAtMost(movements.size)
        val pageItems = movements.subList(fromIndex, toIndex)
        val nextPage = if (toIndex < movements.size) page + 1 else null

        return FakeBackendResult(
            code = 200,
            body = MovementPageDto(
                items = pageItems,
                currentPage = page,
                nextPage = nextPage,
                totalCount = movements.size,
            ),
        )
    }

    private fun issueSession(): SessionDto {
        currentAccessToken = "access-${UUID.randomUUID()}"
        currentRefreshToken = "refresh-${UUID.randomUUID()}"
        accessTokenExpiryMillis = System.currentTimeMillis() + ACCESS_TOKEN_TTL_MS
        return SessionDto(
            accessToken = currentAccessToken.orEmpty(),
            refreshToken = currentRefreshToken.orEmpty(),
            userName = userName,
            expiresAtMillis = accessTokenExpiryMillis,
        )
    }

    private fun isAuthorized(headerValue: String?): Boolean {
        val token = headerValue?.removePrefix("Bearer ")?.trim()
        return token != null && token == currentAccessToken && System.currentTimeMillis() < accessTokenExpiryMillis
    }

    private fun unauthorized(): FakeBackendResult = FakeBackendResult(
        code = 401,
        body = mapOf("message" to "No autorizado."),
    )

    private fun buildMovements(): List<MovementDto> {
        val seedTemplates = listOf(
            Template("Pago con tarjeta", "Cafeteria Central", -148.90, "CARD"),
            Template("Transferencia recibida", "Nomina empresa", 18500.0, "TRANSFER"),
            Template("Pago de servicio", "Electricidad", -920.35, "SERVICE"),
            Template("Compra en supermercado", "Mercado Norte", -1340.22, "CARD"),
            Template("Transferencia enviada", "Ahorro personal", -2400.0, "TRANSFER"),
            Template("Reembolso", "Comercio digital", 320.75, "REFUND"),
        )

        var runningBalance = 25890.18

        return (0 until 72).map { index ->
            val template = seedTemplates[index % seedTemplates.size]
            val balanceAfter = runningBalance
            runningBalance -= template.amount

            MovementDto(
                id = "mov-${index + 1}",
                accountId = DemoConfig.accountId,
                title = template.title,
                description = template.description,
                amount = template.amount,
                balanceAfter = balanceAfter,
                bookedAtMillis = System.currentTimeMillis() - (index * SIX_HOURS_MS),
                type = template.type,
            )
        }.sortedByDescending { it.bookedAtMillis }
    }

    private data class Template(
        val title: String,
        val description: String,
        val amount: Double,
        val type: String,
    )

    private companion object {
        const val ACCESS_TOKEN_TTL_MS = 45_000L
        const val SIX_HOURS_MS = 6L * 60L * 60L * 1000L
    }
}

data class FakeBackendResult(
    val code: Int,
    val body: Any,
)
