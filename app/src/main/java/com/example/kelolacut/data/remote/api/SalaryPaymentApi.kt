package com.example.kelolacut.data.remote.api

import com.example.kelolacut.data.remote.dto.request.CreateSalaryPaymentRequest
import com.example.kelolacut.data.remote.dto.response.ApiResponse
import com.example.kelolacut.data.remote.dto.response.SalaryOverviewResponse
import com.example.kelolacut.data.remote.dto.response.SalaryPaymentDto
import com.example.kelolacut.data.remote.dto.response.SalaryPaymentList
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.Response

interface SalaryPaymentApi {
    @GET("salary-payments/overview")
    suspend fun overview(@Query("periode") periode: String): Response<ApiResponse<SalaryOverviewResponse>>

    @POST("salary-payments")
    suspend fun create(@Body body: CreateSalaryPaymentRequest): Response<ApiResponse<SalaryPaymentDto>>

    @GET("salary-payments")
    suspend fun getAll(
        @Query("periode") periode: String? = null,
        @Query("barberId") barberId: Int? = null,
        @Query("search") search: String? = null
    ): Response<ApiResponse<SalaryPaymentList>>
}
