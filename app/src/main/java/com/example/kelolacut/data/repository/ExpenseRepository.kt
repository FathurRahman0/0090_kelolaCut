package com.example.kelolacut.data.repository

import com.example.kelolacut.data.remote.api.ExpenseApi
import com.example.kelolacut.data.remote.dto.request.ExpenseRequest
import com.example.kelolacut.data.remote.dto.response.ExpenseDto
import com.example.kelolacut.data.remote.dto.response.ExpenseList
import com.example.kelolacut.data.remote.dto.response.RemoveExpenseResult
import com.example.kelolacut.data.remote.safeApiCall
import com.example.kelolacut.utils.Resource

class ExpenseRepository(private val api: ExpenseApi) {
    suspend fun categories(): Resource<List<String>> = safeApiCall { api.categories() }

    suspend fun getAll(
        search: String? = null,
        kategori: String? = null,
        start: String? = null,
        end: String? = null
    ): Resource<ExpenseList> = safeApiCall { api.getAll(search, kategori, start, end) }

    suspend fun getById(id: Int): Resource<ExpenseDto> = safeApiCall { api.getById(id) }

    suspend fun create(request: ExpenseRequest): Resource<ExpenseDto> = safeApiCall { api.create(request) }

    suspend fun update(id: Int, request: ExpenseRequest): Resource<ExpenseDto> =
        safeApiCall { api.update(id, request) }

    suspend fun delete(id: Int): Resource<RemoveExpenseResult> = safeApiCall { api.delete(id) }
}
