package com.example.kelolacut.data.repository

import com.example.kelolacut.data.remote.api.IncomeApi
import com.example.kelolacut.data.remote.dto.request.IncomeRequest
import com.example.kelolacut.data.remote.dto.response.IncomeDto
import com.example.kelolacut.data.remote.dto.response.IncomeList
import com.example.kelolacut.data.remote.dto.response.RemoveIncomeResult
import com.example.kelolacut.data.remote.safeApiCall
import com.example.kelolacut.utils.Resource

class IncomeRepository(private val api: IncomeApi) {
    suspend fun getAll(
        search: String? = null,
        sumber: String? = null,
        start: String? = null,
        end: String? = null
    ): Resource<IncomeList> = safeApiCall { api.getAll(search, sumber, start, end) }

    suspend fun getById(id: Int): Resource<IncomeDto> = safeApiCall { api.getById(id) }

    suspend fun create(request: IncomeRequest): Resource<IncomeDto> = safeApiCall { api.create(request) }

    suspend fun update(id: Int, request: IncomeRequest): Resource<IncomeDto> =
        safeApiCall { api.update(id, request) }

    suspend fun delete(id: Int): Resource<RemoveIncomeResult> = safeApiCall { api.delete(id) }
}
