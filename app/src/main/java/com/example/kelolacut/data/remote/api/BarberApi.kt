package com.example.kelolacut.data.remote.api

import com.example.kelolacut.data.remote.dto.request.BarberRequest
import com.example.kelolacut.data.remote.dto.request.ChangeSalaryRequest
import com.example.kelolacut.data.remote.dto.request.StatusRequest
import com.example.kelolacut.data.remote.dto.response.ApiResponse
import com.example.kelolacut.data.remote.dto.response.BarberDto
import com.example.kelolacut.data.remote.dto.response.RemoveBarberResult
import com.example.kelolacut.data.remote.dto.response.SalaryHistoryDto
import com.example.kelolacut.data.remote.dto.response.SalaryHistoryResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.Response

interface BarberApi {
    @GET("barbers")
    suspend fun getAll(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<BarberDto>>>

    @GET("barbers/{id}")
    suspend fun getById(@Path("id") id: Int): Response<ApiResponse<BarberDto>>

    @POST("barbers")
    suspend fun create(@Body body: BarberRequest): Response<ApiResponse<BarberDto>>

    @PUT("barbers/{id}")
    suspend fun update(@Path("id") id: Int, @Body body: BarberRequest): Response<ApiResponse<BarberDto>>

    @PATCH("barbers/{id}/status")
    suspend fun updateStatus(@Path("id") id: Int, @Body body: StatusRequest): Response<ApiResponse<BarberDto>>

    @DELETE("barbers/{id}")
    suspend fun delete(@Path("id") id: Int): Response<ApiResponse<RemoveBarberResult>>

    @PUT("barbers/{id}/salary")
    suspend fun changeSalary(@Path("id") id: Int, @Body body: ChangeSalaryRequest): Response<ApiResponse<SalaryHistoryDto>>

    @GET("barbers/{id}/salary-history")
    suspend fun salaryHistory(@Path("id") id: Int): Response<ApiResponse<SalaryHistoryResponse>>
}
