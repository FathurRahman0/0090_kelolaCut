package com.example.kelolacut.domain.repository

import com.example.kelolacut.domain.model.Barber
import com.example.kelolacut.domain.model.BarberSalaryHistory

interface BarberRepository {

    suspend fun getBarbers(): Result<List<Barber>>

    suspend fun getBarberDetail(barberId: Int): Result<Barber?>

    suspend fun updateBarber(barber: Barber): Result<Barber>

    suspend fun getSalaryHistory(
        barberId: Int
    ): Result<List<BarberSalaryHistory>>

    // Tambah karyawan baru (gaji awal otomatis Rp3.000.000 dari server)
    suspend fun addBarber(barber: Barber): Result<Barber>

    // Hasil true = dinonaktifkan karena punya riwayat, false = dihapus permanen
    suspend fun deleteBarber(barberId: Int): Result<Boolean>

    suspend fun setActive(barberId: Int, isActive: Boolean): Result<Barber>

    // Gaji baru berlaku mulai tanggal 1 bulan berikutnya
    suspend fun changeSalary(
        barberId: Int,
        newSalary: Long,
        changeDate: String? = null
    ): Result<BarberSalaryHistory>
}
