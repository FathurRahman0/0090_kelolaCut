package com.example.kelolacut.data.repository

import com.example.kelolacut.data.remote.api.KelolaCutApiService
import com.example.kelolacut.data.remote.dto.request.IncomeRequest
import com.example.kelolacut.data.remote.dto.response.IncomeDto
import com.example.kelolacut.data.remote.dto.response.IncomeList
import com.example.kelolacut.data.remote.dto.response.RemoveIncomeResult
import com.example.kelolacut.data.remote.safeApiCall
import com.example.kelolacut.utils.Resource

class IncomeRepository(private val api: KelolaCutApiService) {
    suspend fun getAll(
        search: String? = null,
        sumber: String? = null,
        start: String? = null,
        end: String? = null
    ): Resource<IncomeList> = safeApiCall { api.getIncomes(search, sumber, start, end) }

    suspend fun getById(id: Int): Resource<IncomeDto> = safeApiCall { api.getIncomeById(id) }

    suspend fun create(request: IncomeRequest): Resource<IncomeDto> = safeApiCall { api.createIncome(request) }

    suspend fun update(id: Int, request: IncomeRequest): Resource<IncomeDto> =
        safeApiCall { api.updateIncome(id, request) }

    suspend fun delete(id: Int): Resource<RemoveIncomeResult> = safeApiCall { api.deleteIncome(id) }
}
