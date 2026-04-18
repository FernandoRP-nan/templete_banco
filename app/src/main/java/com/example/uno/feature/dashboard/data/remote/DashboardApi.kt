package com.example.uno.feature.dashboard.data.remote

import com.example.uno.feature.dashboard.data.remote.dto.AccountSummaryDto
import retrofit2.http.GET

interface DashboardApi {

    @GET("accounts/summary")
    suspend fun getSummary(): AccountSummaryDto
}
