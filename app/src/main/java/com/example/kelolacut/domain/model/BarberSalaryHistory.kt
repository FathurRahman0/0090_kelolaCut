package com.example.kelolacut.domain.model

// Satu perubahan gaji. Tanggal berformat YYYY-MM-DD.
data class BarberSalaryHistory(
    val id: Int,
    val previousSalary: Long,
    val newSalary: Long,
    val changeDate: String,
    val effectiveDate: String
)
