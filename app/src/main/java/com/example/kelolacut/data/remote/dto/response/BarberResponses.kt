package com.example.kelolacut.data.remote.dto.response

import com.google.gson.annotations.SerializedName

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
