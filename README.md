# KelolaCut

**KelolaCut** adalah aplikasi **Manajemen Keuangan & Operasional Barbershop Berbasis Android** yang dirancang khusus untuk **Owner Barbershop** (tanpa akun atau akses login karyawan sesuai batasan ruang lingkup SRS v1.1). Aplikasi ini membantu Owner memantau pendapatan, pengeluaran, penggajian karyawan, stok inventaris, serta laporan arus keuangan secara terpusat dan terstruktur.

---

## Teknologi & Arsitektur

| Lapisan / Komponen | Teknologi |
| --- | --- |
| Bahasa & UI Toolkit | Kotlin, Jetpack Compose, Material 3 (Custom Natural Barbershop Design System, bebas warna ungu default) |
| Target SDK | `minSdk = 26` (Android 8.0 Oreo), `compileSdk = 37`, `targetSdk = 37` |
| Arsitektur | MVVM (`data`, `domain`, `di`, `ui`, `utils`) dengan manual dependency injection (`AppContainer`) |
| Navigasi | Navigation Compose (`NavGraph`, `BarberNavGraph`, `FinanceNavGraph`) |
| Networking & Auth | Retrofit 2, Gson Converter, OkHttp 4 (`AuthInterceptor` & `TokenAuthenticator` untuk *silent token refresh* dan penanganan sesi kedaluwarsa) |
| Penyimpanan Lokal | Jetpack DataStore Preferences (`TokenManager`), Local File Storage `filesDir` (`PhotoStorage` untuk foto karyawan) |
| Pemuatan Gambar | Coil Compose (`AsyncImage`) |

### Struktur Paket Utama
```text
app/src/main/java/com/example/kelolacut/
├── data/
│   ├── local/          # TokenManager (DataStore) & PhotoStorage (filesDir)
│   ├── model/          # Mapper DTO <-> domain model
│   ├── remote/         # ApiConfig, ApiValues, SafeApiCall, Retrofit API, DTO, Interceptor/Authenticator
│   └── repository/     # Implementasi repository per modul
├── di/                 # AppContainer (dependency wiring)
├── domain/             # Model domain & kontrak repository
├── ui/
│   ├── components/     # Komponen UI reusable (TopBar, BottomBar, PeriodSelector, ChoiceSelector, dll.)
│   ├── navigation/     # Screen, NavGraph, BarberNavGraph, FinanceNavGraph
│   ├── screens/        # Seluruh layar Compose per fitur
│   ├── theme/          # Color, Theme, Type, Dimens (palet WarmCream, ForestGreen, WalnutBrown)
│   └── viewmodel/      # StateFlow ViewModel per fitur & AppViewModelProvider
└── utils/              # AppText, BusinessRules, Formatters, PeriodHelper, Resource, TextHelper
```

---

## Fitur Utama (Sesuai SRS v1.1)

- **Autentikasi Owner:** Layar *Welcome*, *Register*, dan *Login* dengan validasi input, pemulihan sesi otomatis dari DataStore, *auto-refresh* JWT token via `TokenAuthenticator`, serta *Logout* dengan dialog konfirmasi.
- **Dashboard Ringkasan:** Filter periode (`Bulan ini`, `Tahun ini`, bulan-bulan sebelumnya), hero *Ringkasan Pemasukan*, metrik *Pengeluaran* & *Keuntungan Bersih*, kartu *Karyawan Aktif* & *Total Barang* yang dapat diklik ke halaman masing-masing (**FR-57**), status *Pembayaran Gaji*, indikator *Stok Rendah* (`Aman` / `Menipis`), dan grafik batang *Performa Pendapatan* dengan indikator nilai puncak.
- **Karyawan & Riwayat Gaji:** Kartu statistik (`Total | Aktif | Tidak Aktif`), pencarian & filter status, kartu karyawan yang menampilkan foto lokal, status, **gaji berlaku** (**FR-24**), serta tanggal bergabung, CRUD karyawan (*soft-deactivate* otomatis jika sudah memiliki riwayat), dan ubah gaji efektif tanggal 1 bulan berikutnya lengkap dengan riwayat perubahan gaji.
- **Inventaris & Pergerakan Stok:** Kartu statistik (`Jenis barang | Menipis | Habis`), pencarian & filter stok rendah, CRUD barang dengan pilihan kategori & satuan terstruktur (+ opsi `Lainnya`), pencatatan *Stok Masuk* (opsional *Dari pembelian* untuk mencatat pengeluaran otomatis) & *Stok Keluar* dengan alasan terstruktur, serta riwayat pergerakan stok *immutable* yang menandai transaksi pengeluaran (**FR-35**).
- **Manajemen Pemasukan:** Filter periode, kartu proporsi sumber pemasukan (`CategoryBreakdownCard`), pencarian, dan CRUD pemasukan dengan dropdown sumber (+ `Lainnya`) serta chip metode penerimaan 1-tap (`Tunai`, `QRIS`, `Transfer`, `Debit`).
- **Manajemen Pengeluaran (Proteksi FR-46):** Filter periode, kartu pintasan *Pembayaran Gaji*, proporsi kategori pengeluaran, dropdown filter kategori kompak, serta penegakan penuh **FR-46**: pengeluaran dari pembayaran gaji tidak dapat diubah/dihapus, sedangkan pengeluaran dari pembelian stok tidak dapat dihapus dan hanya mengizinkan perubahan pada 4 field (nominal, tanggal, metode pembayaran, catatan).
- **Pembayaran Gaji & Riwayat Pembayaran:** Konfirmasi pembayaran gaji bulanan sesuai nominal yang berlaku pada periode terpilih, serta *Riwayat Pembayaran* *immutable* lengkap dengan pencarian nama karyawan dan filter periode (**FR-52**).
- **Laporan Keuangan:** Filter periode mendukung `Bulan ini`, `Tahun ini`, bulan-bulan sebelumnya, serta **Rentang Tanggal Khusus (`start`–`end`)** (**FR-60**), ringkasan *Total Pemasukan* & *Total Pengeluaran*, kartu *Keuntungan Bersih* dengan pill *Margin %* (aman pembagian 0), grafik batang berkelompok *Arus Keuangan* (Pemasukan vs Pengeluaran), dan rincian terpisah untuk *Pemasukan*, *Pengeluaran*, dan *Pembayaran Gaji*.
- **Menu Tambah Cepat (`+`):** *Modal Bottom Sheet* berisi tepat 3 pintasan operasional sesuai **FR-59** (*Tambah Pemasukan*, *Tambah Pengeluaran*, *Pembayaran Gaji*).
- **Profil Owner:** Menampilkan avatar inisial, nama, dan email Owner serta tombol *Keluar* dengan dialog konfirmasi (**FR-20**).

---

## Cara Menjalankan Proyek

### Prasyarat
1. **Android Studio** (dengan JBR/JDK bawaan dan Android SDK terbaru).
2. Emulator Android atau perangkat fisik minimal **Android 8.0 (API 26)**.
3. Server backend **`0090_API_KelolaCut`** aktif dan berjalan (default port `3000`, prefix `/api/v1/`).

### Konfigurasi `BASE_URL`
Buka [ApiConfig.kt](app/src/main/java/com/example/kelolacut/data/remote/ApiConfig.kt) dan sesuaikan nilai `BASE_URL` (harus diakhiri `/`):

| Lingkungan Pengujian | Nilai `BASE_URL` |
| --- | --- |
| Emulator dengan `adb reverse tcp:3000 tcp:3000` *(aktif saat ini)* | `http://127.0.0.1:3000/api/v1/` |
| Emulator Android standar | `http://10.0.2.2:3000/api/v1/` |
| Perangkat fisik (satu jaringan Wi-Fi) | `http://<IP-LAPTOP>:3000/api/v1/` |
| Backend hasil deploy | `https://<domain-server>/api/v1/` |

### Menjalankan & Menguji via Gradle
1. Buka folder proyek di Android Studio lalu tunggu proses *Gradle Sync* selesai.
2. Pilih perangkat/emulator lalu tekan **Run** (`app`).
3. Untuk menjalankan unit test dan build debug dari terminal (pastikan `JAVA_HOME` mengarah ke JDK/JBR Android Studio):
   ```powershell
   .\gradlew.bat testDebugUnitTest assembleDebug
   ```

---

## Riwayat Progres Pengembangan

- **Minggu 9 (24–25 November 2026):** Inisialisasi proyek KelolaCut (Kotlin, Jetpack Compose, Material 3) dan penyusunan struktur paket arsitektur MVVM (`data`, `domain`, `di`, `ui`, `utils`).
- **Minggu 10 (25 November 2026):** Definisi palet warna *Modern Natural Barbershop* (`Color.kt`), konfigurasi tipografi & tema (`Type.kt`, `Theme.kt`), struktur dasar *Navigation Compose* (`Screen.kt`, `NavGraph.kt`), serta implementasi `LoginScreen`, `KelolaCutTextField`, dan validasi `AuthViewModel`.
- **Minggu 11 (26 November 2026):** Implementasi antarmuka `RegisterScreen`, validasi pendaftaran akun Owner pada `AuthViewModel`, serta integrasi navigasi Login–Register.
- **Minggu 12 (4 Desember 2026):** Refactor komponen autentikasi reusable (`AuthLayout`, indikator *loading*), pembaruan tata letak `LoginScreen` & `RegisterScreen`, dan penambahan `WelcomeScreen` ke grafik navigasi.
- **Minggu 13 (Desember 2026):** Integrasi REST API `/api/v1/` (`0090_API_KelolaCut`), manajemen token JWT (`TokenManager` DataStore, `AuthInterceptor`, `TokenAuthenticator`, `SafeApiCall`), serta implementasi modul *Dashboard*, *Karyawan*, penyimpanan foto lokal (`PhotoStorage`), dan *Riwayat Gaji Karyawan*.
- **Minggu 14 (Desember 2026):** Implementasi penuh fitur operasional & keuangan sesuai SRS v1.1: modul *Inventaris & Pergerakan Stok* (FR-35), *Pemasukan*, *Pengeluaran* dengan proteksi FR-46, *Pembayaran Gaji & Riwayat Pembayaran* (FR-52), *Laporan Keuangan*, *Menu Tambah Cepat* (FR-59), dan *Profil Owner* (FR-20).
- **Minggu 15 (30 Desember 2026):** Polesan akhir UI/UX *production-ready*: penyempurnaan *design system* natural bebas warna ungu Material 3, penambahan `PeriodSelector`, `KelolaCutFilterChip`, `CategoryBreakdownCard`, filter rentang tanggal khusus laporan (FR-60), grafik *Arus Keuangan*, indikator margin, konversi seluruh input pilihan form/dialog ke `DropdownField` (+ opsi `Lainnya`) dan chip 1-tap `PaymentMethodSelector` dengan kompatibilitas mode Edit, sentralisasi teks UI ke `strings.xml`, konfigurasi `minSdk = 26`, audit kebersihan repositori, serta pembaruan dokumentasi `README.md`.
