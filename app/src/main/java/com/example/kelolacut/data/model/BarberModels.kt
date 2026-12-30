package com.example.kelolacut.data.model

import com.example.kelolacut.data.remote.dto.request.BarberRequest
import com.example.kelolacut.data.remote.dto.response.BarberDto
import com.example.kelolacut.data.remote.dto.response.SalaryHistoryDto
import com.example.kelolacut.domain.model.Barber
import com.example.kelolacut.domain.model.BarberSalaryHistory

// Pengubah bentuk data antara DTO (dari API) dan model domain yang dipakai layar.

// Catatan: API dan SRS tidak memiliki field "role", jadi diisi nilai tetap "Barber".
fun BarberDto.toDomain(): Barber = Barber(
    id = idBarber,
    name = nama.orEmpty(),
    role = "Barber",
    phone = noTelepon.orEmpty(),
    address = alamat.orEmpty(),
    joinDate = tanggalBergabung.orEmpty(),   // format API: YYYY-MM-DD
    photoUrl = foto,
    isActive = statusAktif,
    currentSalary = gajiSekarang.toLong()
)

// joinDate harus berformat YYYY-MM-DD saat dikirim ke API
fun Barber.toRequest(): BarberRequest = BarberRequest(
    nama = name.trim(),
    tanggalBergabung = joinDate,
    noTelepon = phone.trim().ifBlank { null },
    alamat = address.trim().ifBlank { null },
    foto = photoUrl,
    statusAktif = isActive
)

fun SalaryHistoryDto.toDomain(): BarberSalaryHistory = BarberSalaryHistory(
    id = idSalaryHistory,
    previousSalary = gajiSebelumnya.toLong(),
    newSalary = gajiBaru.toLong(),
    changeDate = tanggalPerubahan.orEmpty(),
    effectiveDate = tanggalBerlaku.orEmpty()
)
