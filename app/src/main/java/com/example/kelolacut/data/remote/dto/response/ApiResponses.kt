package com.example.kelolacut.data.remote.dto.response

import com.google.gson.annotations.SerializedName

// === ENVELOPE & ERROR ===
// Bentuk umum response dari API: { "success", "message", "data" }
data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null
)

// Dipakai untuk membaca pesan kesalahan dari response 4xx dan 5xx
data class ErrorBody(
    val success: Boolean = false,
    val message: String? = null
)

// === AUTH ===
data class UserDto(
    @SerializedName("id_user") val idUser: Int = 0,
    @SerializedName("nama") val nama: String? = null,
    @SerializedName("email") val email: String? = null
)

data class LoginData(
    @SerializedName("user") val user: UserDto? = null,
    @SerializedName("accessToken") val accessToken: String? = null,
    @SerializedName("refreshToken") val refreshToken: String? = null
)

data class TokenData(
    @SerializedName("accessToken") val accessToken: String? = null,
    @SerializedName("refreshToken") val refreshToken: String? = null
)

// === DASHBOARD ===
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

// === BARBER ===
data class BarberDto(
    @SerializedName("id_barber") val idBarber: Int = 0,
    @SerializedName("id_user") val idUser: Int = 0,
    @SerializedName("nama") val nama: String? = null,
    @SerializedName("no_telepon") val noTelepon: String? = null,
    @SerializedName("alamat") val alamat: String? = null,
    @SerializedName("foto") val foto: String? = null,
    @SerializedName("tanggal_bergabung") val tanggalBergabung: String? = null,
    @SerializedName("gaji_sekarang") val gajiSekarang: Double = 0.0,
    @SerializedName("status_aktif") val statusAktif: Boolean = true
)

data class SalaryHistoryDto(
    @SerializedName("id_salary_history") val idSalaryHistory: Int = 0,
    @SerializedName("id_barber") val idBarber: Int = 0,
    @SerializedName("gaji_sebelumnya") val gajiSebelumnya: Double = 0.0,
    @SerializedName("gaji_baru") val gajiBaru: Double = 0.0,
    @SerializedName("tanggal_perubahan") val tanggalPerubahan: String? = null,
    @SerializedName("tanggal_berlaku") val tanggalBerlaku: String? = null
)

data class SalaryHistoryResponse(
    @SerializedName("id_barber") val idBarber: Int = 0,
    @SerializedName("nama") val nama: String? = null,
    @SerializedName("gaji_berlaku") val gajiBerlaku: Double = 0.0,
    @SerializedName("riwayat") val riwayat: List<SalaryHistoryDto> = emptyList()
)

data class RemoveBarberResult(
    @SerializedName("id_barber") val idBarber: Int = 0,
    @SerializedName("dinonaktifkan") val dinonaktifkan: Boolean = false
)

// === INCOME ===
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

// === EXPENSE ===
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

// === INVENTORY ===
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

// === SALARY PAYMENT ===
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

// === REPORT ===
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
