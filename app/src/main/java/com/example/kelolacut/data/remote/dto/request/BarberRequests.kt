package com.example.kelolacut.data.remote.dto.request

import com.google.gson.annotations.SerializedName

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
