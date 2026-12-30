package com.example.kelolacut.data.repository

import com.example.kelolacut.data.model.toDomain
import com.example.kelolacut.data.model.toRequest
import com.example.kelolacut.data.remote.api.BarberApi
import com.example.kelolacut.data.remote.dto.request.ChangeSalaryRequest
import com.example.kelolacut.data.remote.dto.request.StatusRequest
import com.example.kelolacut.data.remote.safeApiCall
import com.example.kelolacut.domain.model.Barber
import com.example.kelolacut.domain.model.BarberSalaryHistory
import com.example.kelolacut.domain.repository.BarberRepository
import com.example.kelolacut.utils.toResult

class BarberRepositoryImpl(private val api: BarberApi) : BarberRepository {

    override suspend fun getBarbers(): Result<List<Barber>> =
        safeApiCall { api.getAll() }.toResult().map { list -> list.map { it.toDomain() } }

    override suspend fun getBarberDetail(barberId: Int): Result<Barber?> =
        safeApiCall { api.getById(barberId) }.toResult().map { it.toDomain() }

    override suspend fun updateBarber(barber: Barber): Result<Barber> =
        safeApiCall { api.update(barber.id, barber.toRequest()) }.toResult().map { it.toDomain() }

    override suspend fun getSalaryHistory(barberId: Int): Result<List<BarberSalaryHistory>> =
        safeApiCall { api.salaryHistory(barberId) }.toResult().map { response ->
            response.riwayat.map { it.toDomain() }
        }

    override suspend fun addBarber(barber: Barber): Result<Barber> =
        safeApiCall { api.create(barber.toRequest()) }.toResult().map { it.toDomain() }

    override suspend fun deleteBarber(barberId: Int): Result<Boolean> =
        safeApiCall { api.delete(barberId) }.toResult().map { it.dinonaktifkan }

    override suspend fun setActive(barberId: Int, isActive: Boolean): Result<Barber> =
        safeApiCall { api.updateStatus(barberId, StatusRequest(isActive)) }.toResult().map { it.toDomain() }

    override suspend fun changeSalary(
        barberId: Int,
        newSalary: Long,
        changeDate: String?
    ): Result<BarberSalaryHistory> =
        safeApiCall {
            api.changeSalary(barberId, ChangeSalaryRequest(newSalary.toDouble(), changeDate))
        }.toResult().map { it.toDomain() }
}
