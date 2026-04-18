package com.example.uno.feature.movements.data.remote

import com.example.uno.feature.movements.data.remote.dto.MovementPageDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface MovementApi {

    @GET("accounts/{accountId}/movements")
    suspend fun getMovements(
        @Path("accountId") accountId: String,
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int,
    ): MovementPageDto
}
