package com.example.kelolacut.data.repository

import com.example.kelolacut.data.remote.api.KelolaCutApiService
import com.example.kelolacut.data.remote.dto.response.ReportResponse
import com.example.kelolacut.data.remote.safeApiCall
import com.example.kelolacut.utils.Resource

class ReportRepository(private val api: KelolaCutApiService) {
    suspend fun report(
        start: String? = null,
        end: String? = null,
        preset: String? = null
    ): Resource<ReportResponse> = safeApiCall { api.getReport(start, end, preset) }
}
