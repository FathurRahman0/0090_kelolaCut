package com.example.kelolacut.data.repository

import com.example.kelolacut.data.remote.api.KelolaCutApiService
import com.example.kelolacut.data.remote.dto.response.DashboardResponse
import com.example.kelolacut.data.remote.safeApiCall
import com.example.kelolacut.utils.Resource

class DashboardRepository(private val api: KelolaCutApiService) {
    // Beri start dan end (YYYY-MM-DD), atau preset "bulan_ini" / "tahun_ini". Kosong = bulan ini.
    suspend fun summary(
        start: String? = null,
        end: String? = null,
        preset: String? = null
    ): Resource<DashboardResponse> = safeApiCall { api.getDashboardSummary(start, end, preset) }
}
