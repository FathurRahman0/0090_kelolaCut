package com.example.kelolacut.data.remote.dto.response

import com.google.gson.annotations.SerializedName

data class ItemDto(
    @SerializedName("id_item") val idItem: Int = 0,
    @SerializedName("nama_barang") val namaBarang: String? = null,
    @SerializedName("kategori") val kategori: String? = null,
    @SerializedName("jumlah_stok") val jumlahStok: Int = 0,
    @SerializedName("satuan") val satuan: String? = null,
    @SerializedName("harga_beli") val hargaBeli: Double = 0.0,
    @SerializedName("stok_minimum") val stokMinimum: Int = 0,
    @SerializedName("status_aktif") val statusAktif: Boolean = true,
    @SerializedName("stok_rendah") val stokRendah: Boolean = false
)

data class MovementDto(
    @SerializedName("id_movement") val idMovement: Int = 0,
    @SerializedName("id_item") val idItem: Int = 0,
    @SerializedName("id_expense") val idExpense: Int? = null,
    @SerializedName("jenis_pergerakan") val jenisPergerakan: String? = null,
    @SerializedName("jumlah") val jumlah: Int = 0,
    @SerializedName("tanggal") val tanggal: String? = null,
    @SerializedName("catatan") val catatan: String? = null
)

data class MovementsResponse(
    @SerializedName("barang") val barang: ItemDto? = null,
    @SerializedName("riwayat") val riwayat: List<MovementDto> = emptyList()
)

data class StockResult(
    @SerializedName("barang") val barang: ItemDto? = null,
    @SerializedName("pergerakan") val pergerakan: MovementDto? = null,
    @SerializedName("pengeluaran") val pengeluaran: ExpenseDto? = null
)

data class RemoveItemResult(
    @SerializedName("id_item") val idItem: Int = 0,
    @SerializedName("dinonaktifkan") val dinonaktifkan: Boolean = false
)
