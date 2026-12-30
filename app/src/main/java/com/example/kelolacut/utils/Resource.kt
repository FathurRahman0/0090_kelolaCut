package com.example.kelolacut.utils

// Hasil pemanggilan API: berhasil membawa data, gagal membawa pesan untuk ditampilkan
sealed class Resource<out T> {
    data class Success<out T>(val data: T, val message: String? = null) : Resource<T>()
    data class Error(val message: String, val code: Int? = null) : Resource<Nothing>()
}

fun <T> Resource<T>.toResult(): Result<T> = when (this) {
    is Resource.Success -> Result.success(this.data)
    is Resource.Error -> Result.failure(Exception(this.message))
}
