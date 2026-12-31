package com.example.kelolacut.utils

import android.content.Context
import androidx.annotation.StringRes

// === APP TEXT ===
// Mengambil teks dari strings.xml di luar layar Compose (repository, safeApiCall).
// Diisi sekali di KelolaCutApp.
object AppText {
    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun get(@StringRes id: Int, vararg args: Any): String = appContext.getString(id, *args)
}

// === RESOURCE ===
// Hasil pemanggilan API: berhasil membawa data, gagal membawa pesan untuk ditampilkan
sealed class Resource<out T> {
    data class Success<out T>(val data: T, val message: String? = null) : Resource<T>()
    data class Error(val message: String, val code: Int? = null) : Resource<Nothing>()
}

fun <T> Resource<T>.toResult(): Result<T> = when (this) {
    is Resource.Success -> Result.success(this.data)
    is Resource.Error -> Result.failure(Exception(this.message))
}

// === BUSINESS RULES ===
// Aturan bisnis dari SRS yang dipakai di layar
object BusinessRules {
    // Gaji awal setiap karyawan (rupiah per bulan)
    const val INITIAL_SALARY = 3_000_000L

    // Panjang nomor telepon yang diterima (sama dengan aturan di server)
    const val PHONE_MIN_DIGITS = 8
    const val PHONE_MAX_DIGITS = 15
    val PHONE_PATTERN = Regex("^\\+?[0-9]{$PHONE_MIN_DIGITS,$PHONE_MAX_DIGITS}$")

    // Batas minimal password saat daftar
    const val MIN_PASSWORD_LENGTH = 6
}

// === TEXT HELPER ===
// Inisial nama untuk avatar, contoh "Fathur Rahman" -> "FR"
fun initialsOf(name: String, maxLetters: Int = 2): String =
    name.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(maxLetters)
        .joinToString("") { it.first().uppercase() }
