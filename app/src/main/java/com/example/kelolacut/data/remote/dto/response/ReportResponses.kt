package com.example.kelolacut.data.remote.dto.response

import com.google.gson.annotations.SerializedName

data class ReportIncomeSection(
    @SerializedName("total") val total: Double = 0.0,
    @SerializedName("items") val items: List<IncomeDto> = emptyList()
)

data class ReportExpenseSection(
    @SerializedName("total") val total: Double = 0.0,
    @SerializedName("items") val items: List<ExpenseDto> = emptyList()
)

data class ReportSalarySection(
    @SerializedName("total") val total: Double = 0.0,
    @SerializedName("items") val items: List<SalaryPaymentDto> = emptyList()
)

data class ReportSummaryDto(
    @SerializedName("total_pemasukan") val totalPemasukan: Double = 0.0,
    @SerializedName("total_pengeluaran") val totalPengeluaran: Double = 0.0,
    @SerializedName("keuntungan_bersih") val keuntunganBersih: Double = 0.0
)

data class ReportResponse(
    @SerializedName("periode") val periode: PeriodDto? = null,
    @SerializedName("pemasukan") val pemasukan: ReportIncomeSection? = null,
    @SerializedName("pengeluaran") val pengeluaran: ReportExpenseSection? = null,
    @SerializedName("gaji") val gaji: ReportSalarySection? = null,
    @SerializedName("ringkasan") val ringkasan: ReportSummaryDto? = null
)
