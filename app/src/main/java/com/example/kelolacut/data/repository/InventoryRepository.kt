package com.example.kelolacut.data.repository

import com.example.kelolacut.data.remote.api.InventoryApi
import com.example.kelolacut.data.remote.dto.request.ItemRequest
import com.example.kelolacut.data.remote.dto.request.StockInRequest
import com.example.kelolacut.data.remote.dto.request.StockOutRequest
import com.example.kelolacut.data.remote.dto.response.ItemDto
import com.example.kelolacut.data.remote.dto.response.MovementsResponse
import com.example.kelolacut.data.remote.dto.response.RemoveItemResult
import com.example.kelolacut.data.remote.dto.response.StockResult
import com.example.kelolacut.data.remote.safeApiCall
import com.example.kelolacut.utils.Resource

class InventoryRepository(private val api: InventoryApi) {
    suspend fun getAll(
        search: String? = null,
        status: String? = null,
        stokRendah: Boolean = false
    ): Resource<List<ItemDto>> = safeApiCall {
        api.getAll(search, status, if (stokRendah) "true" else null)
    }

    suspend fun lowStock(): Resource<List<ItemDto>> = safeApiCall { api.lowStock() }

    suspend fun getById(id: Int): Resource<ItemDto> = safeApiCall { api.getById(id) }

    suspend fun create(request: ItemRequest): Resource<ItemDto> = safeApiCall { api.create(request) }

    suspend fun update(id: Int, request: ItemRequest): Resource<ItemDto> =
        safeApiCall { api.update(id, request) }

    suspend fun delete(id: Int): Resource<RemoveItemResult> = safeApiCall { api.delete(id) }

    suspend fun stockIn(id: Int, request: StockInRequest): Resource<StockResult> =
        safeApiCall { api.stockIn(id, request) }

    suspend fun stockOut(id: Int, request: StockOutRequest): Resource<StockResult> =
        safeApiCall { api.stockOut(id, request) }

    suspend fun movements(id: Int): Resource<MovementsResponse> = safeApiCall { api.movements(id) }
}
