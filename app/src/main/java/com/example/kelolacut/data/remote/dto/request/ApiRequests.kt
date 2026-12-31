package com.example.kelolacut.data.remote.dto.request

import com.google.gson.annotations.SerializedName

// === AUTH ===
data class RegisterRequest(
    @SerializedName("nama") val nama: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("konfirmasi_password") val konfirmasiPassword: String
)

data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class RefreshRequest(
    @SerializedName("refreshToken") val refreshToken: String
)

// === BARBER ===
data class BarberRequest(
    @SerializedName("nama") val nama: String,
    @SerializedName("tanggal_bergabung") val tanggalBergabung: String,
    @SerializedName("no_telepon") val noTelepon: String? = null,
    @SerializedName("alamat") val alamat: String? = null,
    @SerializedName("foto") val foto: String? = null,
    @SerializedName("status_aktif") val statusAktif: Boolean? = null
)

data class StatusRequest(
    @SerializedName("status_aktif") val statusAktif: Boolean
)

data class ChangeSalaryRequest(
    @SerializedName("gaji_baru") val gajiBaru: Double,
    @SerializedName("tanggal_perubahan") val tanggalPerubahan: String? = null
)

// === FINANCE (INCOME & EXPENSE) ===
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

// === INVENTORY ===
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

// === SALARY PAYMENT ===
data class CreateSalaryPaymentRequest(
    @SerializedName("id_barber") val idBarber: Int,
    @SerializedName("periode") val periode: String,
    @SerializedName("tanggal_pembayaran") val tanggalPembayaran: String? = null
)
