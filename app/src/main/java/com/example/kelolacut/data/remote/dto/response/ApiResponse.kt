package com.example.kelolacut.data.remote.dto.response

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
