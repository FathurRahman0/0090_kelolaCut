package com.example.kelolacut.data.remote.dto.response

import com.google.gson.annotations.SerializedName

data class OverviewItemDto(
    @SerializedName("id_barber") val idBarber: Int = 0,
    @SerializedName("nama") val nama: String? = null,
    @SerializedName("foto") val foto: String? = null,
    @SerializedName("status_aktif") val statusAktif: Boolean = true,
    @SerializedName("periode") val periode: String? = null,
    @SerializedName("gaji") val gaji: Double = 0.0,
    @SerializedName("status") val status: String? = null,
    @SerializedName("id_salary_payment") val idSalaryPayment: Int? = null,
    @SerializedName("tanggal_pembayaran") val tanggalPembayaran: String? = null
)

data class OverviewSummaryDto(
    @SerializedName("total_dibayar") val totalDibayar: Double = 0.0,
    @SerializedName("jumlah_sudah_dibayar") val jumlahSudahDibayar: Int = 0,
    @SerializedName("jumlah_belum_dibayar") val jumlahBelumDibayar: Int = 0
)

data class SalaryOverviewResponse(
    @SerializedName("periode") val periode: String? = null,
    @SerializedName("ringkasan") val ringkasan: OverviewSummaryDto? = null,
    @SerializedName("items") val items: List<OverviewItemDto> = emptyList()
)

data class SalaryPaymentDto(
    @SerializedName("id_salary_payment") val idSalaryPayment: Int = 0,
    @SerializedName("id_barber") val idBarber: Int = 0,
    @SerializedName("id_expense") val idExpense: Int? = null,
    @SerializedName("periode_gaji") val periodeGaji: String? = null,
    @SerializedName("jumlah_gaji") val jumlahGaji: Double = 0.0,
    @SerializedName("status") val status: String? = null,
    @SerializedName("tanggal_pembayaran") val tanggalPembayaran: String? = null,
    @SerializedName("nama") val nama: String? = null,
    @SerializedName("pengeluaran") val pengeluaran: ExpenseDto? = null
)

data class SalaryPaymentList(
    @SerializedName("total") val total: Double = 0.0,
    @SerializedName("items") val items: List<SalaryPaymentDto> = emptyList()
)
