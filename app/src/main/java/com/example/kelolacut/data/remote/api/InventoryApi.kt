package com.example.kelolacut.data.remote.api

import com.example.kelolacut.data.remote.dto.request.ItemRequest
import com.example.kelolacut.data.remote.dto.request.StockInRequest
import com.example.kelolacut.data.remote.dto.request.StockOutRequest
import com.example.kelolacut.data.remote.dto.response.ApiResponse
import com.example.kelolacut.data.remote.dto.response.ItemDto
import com.example.kelolacut.data.remote.dto.response.MovementsResponse
import com.example.kelolacut.data.remote.dto.response.RemoveItemResult
import com.example.kelolacut.data.remote.dto.response.StockResult
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface InventoryApi {
    @GET("inventory")
    suspend fun getAll(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null,
        @Query("stokRendah") stokRendah: String? = null
    ): Response<ApiResponse<List<ItemDto>>>

    @GET("inventory/stok-rendah")
    suspend fun lowStock(): Response<ApiResponse<List<ItemDto>>>

    @GET("inventory/{id}")
    suspend fun getById(@Path("id") id: Int): Response<ApiResponse<ItemDto>>

    @POST("inventory")
    suspend fun create(@Body request: ItemRequest): Response<ApiResponse<ItemDto>>

    @PUT("inventory/{id}")
    suspend fun update(
        @Path("id") id: Int,
        @Body request: ItemRequest
    ): Response<ApiResponse<ItemDto>>

    @DELETE("inventory/{id}")
    suspend fun delete(@Path("id") id: Int): Response<ApiResponse<RemoveItemResult>>

    @POST("inventory/{id}/stok-masuk")
    suspend fun stockIn(
        @Path("id") id: Int,
        @Body request: StockInRequest
    ): Response<ApiResponse<StockResult>>

    @POST("inventory/{id}/stok-keluar")
    suspend fun stockOut(
        @Path("id") id: Int,
        @Body request: StockOutRequest
    ): Response<ApiResponse<StockResult>>

    @GET("inventory/{id}/riwayat")
    suspend fun movements(@Path("id") id: Int): Response<ApiResponse<MovementsResponse>>
}
