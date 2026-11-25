📅 **Minggu 9 (24 November 2026)**

- **Inisialisasi Proyek**: Commit awal proyek KelolaCut menggunakan Kotlin, Jetpack Compose, dan Material 3.
- **Struktur Paket MVVM**: Pembuatan struktur folder arsitektur MVVM yang memisahkan `data`, `domain`, `ui` (komponen, navigasi, layar, tema, dan viewmodel), `di`, serta `utils`.

📅 **Minggu 10 (25 November 2026)**

- **Palet Warna KelolaCut**: Pembuatan `Color.kt` dengan palet Modern Natural Barbershop (Deep Forest Green, Walnut Brown, Wood Beige, Warm Cream, dan putih).
- **Tipografi dan Tema Aplikasi**: Konfigurasi `Type.kt` (tipografi Material 3) serta `Theme.kt` yang berisi `LightColorScheme`, `DarkColorScheme`, dan `KelolaCutTheme`.
- **Struktur Navigasi Dasar**: Penambahan Navigation Compose, pendaftaran rute pada `Screen.kt` dan `NavGraph.kt`, serta integrasi di `MainActivity.kt`. Seluruh rute sudah terdaftar dengan halaman sementara.
- **Tampilan Masuk dan AuthViewModel**: Pembuatan `LoginScreen.kt`, komponen kolom isian yang dapat dipakai ulang (`KelolaCutTextField.kt`), dan `AuthViewModel.kt` dengan validasi email serta password yang tidak boleh kosong.
- **Penyempurnaan Desain Halaman Masuk**: Pembaruan tampilan dengan tombol Masuk yang nonaktif sampai formulir terisi, ikon bergaya garis, tautan menuju halaman Daftar, dan slogan di bagian bawah layar.
