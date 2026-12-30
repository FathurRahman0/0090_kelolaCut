package com.example.kelolacut.data.remote.dto.request

import com.google.gson.annotations.SerializedName

data class CreateSalaryPaymentRequest(
    @SerializedName("id_barber") val idBarber: Int,
    @SerializedName("periode") val periode: String,
    @SerializedName("tanggal_pembayaran") val tanggalPembayaran: String? = null
)
