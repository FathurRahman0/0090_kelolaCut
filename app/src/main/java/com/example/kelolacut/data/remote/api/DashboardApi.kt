package com.example.kelolacut.data.remote.api

import com.example.kelolacut.data.remote.dto.response.ApiResponse
import com.example.kelolacut.data.remote.dto.response.DashboardResponse
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.Response

interface DashboardApi {
    @GET("dashboard")
    suspend fun summary(
        @Query("start") start: String? = null,
        @Query("end") end: String? = null,
        @Query("preset") preset: String? = null
    ): Response<ApiResponse<DashboardResponse>>
}
