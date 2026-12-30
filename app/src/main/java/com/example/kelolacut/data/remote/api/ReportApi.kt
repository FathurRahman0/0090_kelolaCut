package com.example.kelolacut.data.remote.api

import com.example.kelolacut.data.remote.dto.response.ApiResponse
import com.example.kelolacut.data.remote.dto.response.ReportResponse
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.Response

interface ReportApi {
    @GET("reports")
    suspend fun report(
        @Query("start") start: String? = null,
        @Query("end") end: String? = null,
        @Query("preset") preset: String? = null
    ): Response<ApiResponse<ReportResponse>>
}
