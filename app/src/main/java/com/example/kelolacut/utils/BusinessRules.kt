package com.example.kelolacut.utils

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
