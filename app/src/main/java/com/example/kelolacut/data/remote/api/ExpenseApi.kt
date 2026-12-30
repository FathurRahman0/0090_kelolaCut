package com.example.kelolacut.data.remote.api

import com.example.kelolacut.data.remote.dto.request.ExpenseRequest
import com.example.kelolacut.data.remote.dto.response.ApiResponse
import com.example.kelolacut.data.remote.dto.response.ExpenseDto
import com.example.kelolacut.data.remote.dto.response.ExpenseList
import com.example.kelolacut.data.remote.dto.response.RemoveExpenseResult
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.Response

interface ExpenseApi {
    @GET("expenses/categories")
    suspend fun categories(): Response<ApiResponse<List<String>>>

    @GET("expenses")
    suspend fun getAll(
        @Query("search") search: String? = null,
        @Query("kategori") kategori: String? = null,
        @Query("start") start: String? = null,
        @Query("end") end: String? = null
    ): Response<ApiResponse<ExpenseList>>

    @GET("expenses/{id}")
    suspend fun getById(@Path("id") id: Int): Response<ApiResponse<ExpenseDto>>

    @POST("expenses")
    suspend fun create(@Body body: ExpenseRequest): Response<ApiResponse<ExpenseDto>>

    @PUT("expenses/{id}")
    suspend fun update(@Path("id") id: Int, @Body body: ExpenseRequest): Response<ApiResponse<ExpenseDto>>

    @DELETE("expenses/{id}")
    suspend fun delete(@Path("id") id: Int): Response<ApiResponse<RemoveExpenseResult>>
}
