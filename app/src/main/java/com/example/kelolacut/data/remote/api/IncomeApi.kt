package com.example.kelolacut.data.remote.api

import com.example.kelolacut.data.remote.dto.request.IncomeRequest
import com.example.kelolacut.data.remote.dto.response.ApiResponse
import com.example.kelolacut.data.remote.dto.response.IncomeDto
import com.example.kelolacut.data.remote.dto.response.IncomeList
import com.example.kelolacut.data.remote.dto.response.RemoveIncomeResult
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.Response

interface IncomeApi {
    @GET("incomes")
    suspend fun getAll(
        @Query("search") search: String? = null,
        @Query("sumber") sumber: String? = null,
        @Query("start") start: String? = null,
        @Query("end") end: String? = null
    ): Response<ApiResponse<IncomeList>>

    @GET("incomes/{id}")
    suspend fun getById(@Path("id") id: Int): Response<ApiResponse<IncomeDto>>

    @POST("incomes")
    suspend fun create(@Body body: IncomeRequest): Response<ApiResponse<IncomeDto>>

    @PUT("incomes/{id}")
    suspend fun update(@Path("id") id: Int, @Body body: IncomeRequest): Response<ApiResponse<IncomeDto>>

    @DELETE("incomes/{id}")
    suspend fun delete(@Path("id") id: Int): Response<ApiResponse<RemoveIncomeResult>>
}
