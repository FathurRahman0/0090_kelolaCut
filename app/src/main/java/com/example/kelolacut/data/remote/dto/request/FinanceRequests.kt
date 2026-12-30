package com.example.kelolacut.data.remote.dto.request

import com.google.gson.annotations.SerializedName

data class IncomeRequest(
    @SerializedName("sumber") val sumber: String,
    @SerializedName("jumlah") val jumlah: Double,
    @SerializedName("tanggal") val tanggal: String,
    @SerializedName("metode_pembayaran") val metodePembayaran: String? = null,
    @SerializedName("catatan") val catatan: String? = null
)

data class ExpenseRequest(
    @SerializedName("nama_pengeluaran") val namaPengeluaran: String,
    @SerializedName("kategori") val kategori: String,
    @SerializedName("jumlah") val jumlah: Double,
    @SerializedName("tanggal") val tanggal: String,
    @SerializedName("metode_pembayaran") val metodePembayaran: String? = null,
    @SerializedName("catatan") val catatan: String? = null
)
