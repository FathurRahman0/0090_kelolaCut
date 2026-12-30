package com.example.kelolacut.data.repository

import com.example.kelolacut.data.remote.api.SalaryPaymentApi
import com.example.kelolacut.data.remote.dto.request.CreateSalaryPaymentRequest
import com.example.kelolacut.data.remote.dto.response.SalaryOverviewResponse
import com.example.kelolacut.data.remote.dto.response.SalaryPaymentDto
import com.example.kelolacut.data.remote.dto.response.SalaryPaymentList
import com.example.kelolacut.data.remote.safeApiCall
import com.example.kelolacut.utils.Resource

class SalaryPaymentRepository(private val api: SalaryPaymentApi) {
    // periode berformat YYYY-MM, contoh "2026-12"
    suspend fun overview(periode: String): Resource<SalaryOverviewResponse> =
        safeApiCall { api.overview(periode) }

    suspend fun confirmPayment(
        idBarber: Int,
        periode: String,
        tanggalPembayaran: String? = null
    ): Resource<SalaryPaymentDto> = safeApiCall {
        api.create(CreateSalaryPaymentRequest(idBarber, periode, tanggalPembayaran))
    }

    suspend fun history(
        periode: String? = null,
        barberId: Int? = null,
        search: String? = null
    ): Resource<SalaryPaymentList> = safeApiCall { api.getAll(periode, barberId, search) }
}
