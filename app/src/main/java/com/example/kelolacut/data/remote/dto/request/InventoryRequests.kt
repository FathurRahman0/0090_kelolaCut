package com.example.kelolacut.data.remote.dto.request

import com.google.gson.annotations.SerializedName

data class ItemRequest(
    @SerializedName("nama_barang") val namaBarang: String,
    @SerializedName("kategori") val kategori: String? = null,
    @SerializedName("satuan") val satuan: String? = null,
    @SerializedName("harga_beli") val hargaBeli: Double? = null,
    @SerializedName("stok_minimum") val stokMinimum: Int? = null,
    @SerializedName("jumlah_stok") val jumlahStok: Int? = null,
    @SerializedName("status_aktif") val statusAktif: Boolean? = null
)

data class StockInRequest(
    @SerializedName("jumlah") val jumlah: Int,
    @SerializedName("tanggal") val tanggal: String? = null,
    @SerializedName("catatan") val catatan: String? = null,
    @SerializedName("dari_pembelian") val dariPembelian: Boolean? = null,
    @SerializedName("harga_beli_satuan") val hargaBeliSatuan: Double? = null,
    @SerializedName("metode_pembayaran") val metodePembayaran: String? = null
)

data class StockOutRequest(
    @SerializedName("jumlah") val jumlah: Int,
    @SerializedName("tanggal") val tanggal: String? = null,
    @SerializedName("catatan") val catatan: String? = null
)
