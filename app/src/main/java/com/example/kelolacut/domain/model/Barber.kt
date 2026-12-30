package com.example.kelolacut.domain.model

data class Barber(
    val id: Int,
    val name: String,
    val role: String,
    val phone: String,
    val address: String,
    val joinDate: String,
    val photoUrl: String? = null,
    val isActive: Boolean = true,
    val currentSalary: Long = 3_000_000L
)
