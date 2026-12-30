package com.example.kelolacut.data.remote

object ApiConfig {
    // Pilih salah satu (harus diakhiri tanda garis miring):
    // - Emulator (port reverse / ADB) : http://127.0.0.1:3000/api/v1/
    // - Emulator Android biasa       : http://10.0.2.2:3000/api/v1/
    // - HP asli (satu Wi-Fi dengan laptop): http://IP-LAPTOP:3000/api/v1/
    // - Setelah deploy               : https://nama-proyek.vercel.app/api/v1/
    const val BASE_URL = "http://127.0.0.1:3000/api/v1/"
}
