package com.example.kelolacut.data.remote.dto.response

import com.google.gson.annotations.SerializedName

data class ExpenseDto(
    @SerializedName("id_expense") val idExpense: Int = 0,
    @SerializedName("id_user") val idUser: Int = 0,
    @SerializedName("nama_pengeluaran") val namaPengeluaran: String? = null,
    @SerializedName("kategori") val kategori: String? = null,
    @SerializedName("jumlah") val jumlah: Double = 0.0,
    @SerializedName("tanggal") val tanggal: String? = null,
    @SerializedName("metode_pembayaran") val metodePembayaran: String? = null,
    @SerializedName("catatan") val catatan: String? = null,
    @SerializedName("terhubung") val terhubung: String? = null
)

data class ExpenseList(
    @SerializedName("total") val total: Double = 0.0,
    @SerializedName("items") val items: List<ExpenseDto> = emptyList()
)

data class RemoveExpenseResult(
    @SerializedName("id_expense") val idExpense: Int = 0
)
