package com.example.kelolacut.data.remote.dto.response

import com.google.gson.annotations.SerializedName

data class IncomeDto(
    @SerializedName("id_income") val idIncome: Int = 0,
    @SerializedName("id_user") val idUser: Int = 0,
    @SerializedName("sumber") val sumber: String? = null,
    @SerializedName("jumlah") val jumlah: Double = 0.0,
    @SerializedName("tanggal") val tanggal: String? = null,
    @SerializedName("metode_pembayaran") val metodePembayaran: String? = null,
    @SerializedName("catatan") val catatan: String? = null
)

data class IncomeList(
    @SerializedName("total") val total: Double = 0.0,
    @SerializedName("items") val items: List<IncomeDto> = emptyList()
)

data class RemoveIncomeResult(
    @SerializedName("id_income") val idIncome: Int = 0
)
