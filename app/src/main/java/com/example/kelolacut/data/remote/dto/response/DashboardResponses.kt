package com.example.kelolacut.data.remote.dto.response

import com.google.gson.annotations.SerializedName

data class PeriodDto(
    @SerializedName("start") val start: String? = null,
    @SerializedName("end") val end: String? = null
)

data class SalarySummaryDto(
    @SerializedName("total_dibayar") val totalDibayar: Double = 0.0,
    @SerializedName("jumlah_sudah_dibayar") val jumlahSudahDibayar: Int = 0,
    @SerializedName("periode_acuan") val periodeAcuan: String? = null,
    @SerializedName("jumlah_belum_dibayar") val jumlahBelumDibayar: Int = 0
)

data class LowStockItemDto(
    @SerializedName("id_item") val idItem: Int = 0,
    @SerializedName("nama_barang") val namaBarang: String? = null,
    @SerializedName("jumlah_stok") val jumlahStok: Int = 0,
    @SerializedName("stok_minimum") val stokMinimum: Int = 0,
    @SerializedName("satuan") val satuan: String? = null
)

data class ChartPointDto(
    @SerializedName("label") val label: String? = null,
    @SerializedName("total") val total: Double = 0.0
)

data class DashboardResponse(
    @SerializedName("periode") val periode: PeriodDto? = null,
    @SerializedName("total_pemasukan") val totalPemasukan: Double = 0.0,
    @SerializedName("total_pengeluaran") val totalPengeluaran: Double = 0.0,
    @SerializedName("keuntungan_bersih") val keuntunganBersih: Double = 0.0,
    @SerializedName("ringkasan_gaji") val ringkasanGaji: SalarySummaryDto? = null,
    @SerializedName("jumlah_karyawan_aktif") val jumlahKaryawanAktif: Int = 0,
    @SerializedName("total_jenis_barang") val totalJenisBarang: Int = 0,
    @SerializedName("stok_rendah") val stokRendah: List<LowStockItemDto> = emptyList(),
    @SerializedName("grafik_pendapatan") val grafikPendapatan: List<ChartPointDto> = emptyList()
)
