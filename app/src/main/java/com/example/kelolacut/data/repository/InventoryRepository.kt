package com.example.kelolacut.data.repository

import com.example.kelolacut.data.remote.api.KelolaCutApiService
import com.example.kelolacut.data.remote.dto.request.ItemRequest
import com.example.kelolacut.data.remote.dto.request.StockInRequest
import com.example.kelolacut.data.remote.dto.request.StockOutRequest
import com.example.kelolacut.data.remote.dto.response.ItemDto
import com.example.kelolacut.data.remote.dto.response.MovementsResponse
import com.example.kelolacut.data.remote.dto.response.RemoveItemResult
import com.example.kelolacut.data.remote.dto.response.StockResult
import com.example.kelolacut.data.remote.safeApiCall
import com.example.kelolacut.utils.Resource

class InventoryRepository(private val api: KelolaCutApiService) {
    suspend fun getAll(
        search: String? = null,
        status: String? = null,
        stokRendah: Boolean = false
    ): Resource<List<ItemDto>> = safeApiCall {
        api.getInventoryItems(search, status, if (stokRendah) "true" else null)
    }

    suspend fun lowStock(): Resource<List<ItemDto>> = safeApiCall { api.getLowStockItems() }

    suspend fun getById(id: Int): Resource<ItemDto> = safeApiCall { api.getInventoryItemById(id) }

    suspend fun create(request: ItemRequest): Resource<ItemDto> = safeApiCall { api.createInventoryItem(request) }

    suspend fun update(id: Int, request: ItemRequest): Resource<ItemDto> =
        safeApiCall { api.updateInventoryItem(id, request) }

    suspend fun delete(id: Int): Resource<RemoveItemResult> = safeApiCall { api.deleteInventoryItem(id) }

    suspend fun stockIn(id: Int, request: StockInRequest): Resource<StockResult> =
        safeApiCall { api.recordStockIn(id, request) }

    suspend fun stockOut(id: Int, request: StockOutRequest): Resource<StockResult> =
        safeApiCall { api.recordStockOut(id, request) }

    suspend fun movements(id: Int): Resource<MovementsResponse> = safeApiCall { api.getInventoryMovements(id) }
}
