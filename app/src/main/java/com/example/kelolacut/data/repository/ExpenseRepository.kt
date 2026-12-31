package com.example.kelolacut.data.repository

import com.example.kelolacut.data.remote.api.KelolaCutApiService
import com.example.kelolacut.data.remote.dto.request.ExpenseRequest
import com.example.kelolacut.data.remote.dto.response.ExpenseDto
import com.example.kelolacut.data.remote.dto.response.ExpenseList
import com.example.kelolacut.data.remote.dto.response.RemoveExpenseResult
import com.example.kelolacut.data.remote.safeApiCall
import com.example.kelolacut.utils.Resource

class ExpenseRepository(private val api: KelolaCutApiService) {
    suspend fun categories(): Resource<List<String>> = safeApiCall { api.getExpenseCategories() }

    suspend fun getAll(
        search: String? = null,
        kategori: String? = null,
        start: String? = null,
        end: String? = null
    ): Resource<ExpenseList> = safeApiCall { api.getExpenses(search, kategori, start, end) }

    suspend fun getById(id: Int): Resource<ExpenseDto> = safeApiCall { api.getExpenseById(id) }

    suspend fun create(request: ExpenseRequest): Resource<ExpenseDto> = safeApiCall { api.createExpense(request) }

    suspend fun update(id: Int, request: ExpenseRequest): Resource<ExpenseDto> =
        safeApiCall { api.updateExpense(id, request) }

    suspend fun delete(id: Int): Resource<RemoveExpenseResult> = safeApiCall { api.deleteExpense(id) }
}
