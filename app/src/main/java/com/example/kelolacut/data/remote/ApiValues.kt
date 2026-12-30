package com.example.kelolacut.data.remote

// Nilai yang dikirim server (bagian dari kontrak API, bukan teks tampilan)
object ApiValues {
    // Asal pengeluaran pada field "terhubung"
    const val LINKED_SALARY = "gaji"
    const val LINKED_STOCK = "stok"

    // Jenis pergerakan stok
    const val MOVEMENT_IN = "Masuk"
    const val MOVEMENT_OUT = "Keluar"
}
