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
│   ├── remote/         # ApiConfig, ApiValues, SafeApiCall, KelolaCutApiService, ApiRequests/ApiResponses, Interceptor/Authenticator
│   └── repository/     # Implementasi repository per modul
├── di/                 # AppContainer (dependency wiring)
├── domain/             # Model domain & kontrak repository
├── ui/
│   ├── components/     # NavigationComponents, FormComponents, CardComponents, CommonComponents
│   ├── navigation/     # Screen, NavGraph, BarberNavGraph, FinanceNavGraph
│   ├── screens/        # Seluruh layar Compose per fitur
│   ├── theme/          # Color, Theme, Type, Dimens (palet WarmCream, ForestGreen, WalnutBrown)
│   └── viewmodel/      # StateFlow ViewModel per fitur & AppViewModelProvider
└── utils/              # AppUtils (AppText, Resource, BusinessRules, initialsOf), Formatters, PeriodHelper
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

## 📅 Riwayat Progres Pengembangan

📅 **Minggu 9 (24 November 2026)**

- **Inisialisasi Proyek**: Commit awal proyek KelolaCut menggunakan Kotlin, Jetpack Compose, dan Material 3.
- **Struktur Paket MVVM**: Pembuatan struktur folder arsitektur MVVM yang memisahkan `data`, `domain`, `ui` (komponen, navigasi, layar, tema, dan viewmodel), `di`, serta `utils`.

📅 **Minggu 10 (25 November 2026)**

- **Palet Warna KelolaCut**: Pembuatan `Color.kt` dengan palet Modern Natural Barbershop (Deep Forest Green, Walnut Brown, Wood Beige, Warm Cream, dan putih).
- **Tipografi dan Tema Aplikasi**: Konfigurasi `Type.kt` (tipografi Material 3) serta `Theme.kt` yang berisi `LightColorScheme`, `DarkColorScheme`, dan `KelolaCutTheme`.
- **Struktur Navigasi Dasar**: Penambahan Navigation Compose, pendaftaran rute pada `Screen.kt` dan `NavGraph.kt`, serta integrasi di `MainActivity.kt`. Seluruh rute sudah terdaftar dengan halaman sementara.
- **Tampilan Masuk dan AuthViewModel**: Pembuatan `LoginScreen.kt`, komponen kolom isian yang dapat dipakai ulang (`KelolaCutTextField.kt`), dan `AuthViewModel.kt` dengan validasi email serta password yang tidak boleh kosong.
- **Penyempurnaan Desain Halaman Masuk**: Pembaruan tampilan dengan tombol Masuk yang nonaktif sampai formulir terisi, ikon bergaya garis, tautan menuju halaman Daftar, dan slogan di bagian bawah layar.
- **Integrasi Halaman Masuk ke Navigasi**: Penghubungan `LoginScreen.kt` ke dalam `NavGraph.kt` sebagai rute masuk utama aplikasi.

📅 **Minggu 11 (26 November 2026)**

- **Tampilan Daftar dan Validasi Formulir**: Pembuatan `RegisterScreen.kt` lengkap dengan validasi input nama lengkap, email, password, serta konfirmasi password pada `AuthViewModel.kt`.
- **Integrasi Halaman Daftar ke Navigasi**: Pendaftaran rute halaman Daftar pada `NavGraph.kt` serta penghubungan alur perpindahan layar dua arah antara `LoginScreen.kt` dan `RegisterScreen.kt`.

📅 **Minggu 12 (4 Desember 2026)**

- **Refactor Halaman Masuk dan Indikator Loading**: Pembaruan tata letak `LoginScreen.kt` menggunakan komponen autentikasi yang seragam serta penambahan indikator *loading* saat proses autentikasi berlangsung.
- **Pembaruan Tata Letak Halaman Daftar**: Penyesuaian antarmuka `RegisterScreen.kt` agar selaras dengan identitas visual halaman Masuk beserta penanganan status *loading*.
- **Penambahan Rute Welcome Screen**: Pendaftaran rute halaman pembuka (`WelcomeScreen`) ke dalam `Screen.kt` dan `NavGraph.kt` sebagai gerbang awal aplikasi menuju halaman Masuk atau Daftar.

📅 **Minggu 13 (30 Desember 2026)**

- **Konfigurasi Gradle, Manifest, dan Bootstrap Aplikasi**: Penetapan `minSdk = 26` pada `app/build.gradle.kts`, penambahan dependensi Retrofit, OkHttp, DataStore, Coil, dan Material Icons, konfigurasi izin jaringan serta `windowSoftInputMode="adjustResize"` pada `AndroidManifest.xml`, dan inisialisasi `KelolaCutApp.kt`.
- **Sentralisasi String UI dan Pembersihan Resource XML**: Pembersihan warna ungu dan teal bawaan template pada `colors.xml` serta pemusatan seluruh teks antarmuka, label, tombol, *placeholder*, pesan validasi, opsi *dropdown*/chip, dan deskripsi aksesibilitas Bahasa Indonesia ke dalam `strings.xml`.
- **Utilitas Format, Aturan Bisnis, dan Filter Periode**: Pembuatan `AppUtils.kt` (`AppText`, `Resource`, `BusinessRules`, `initialsOf`), `Formatters.kt` (format mata uang Rupiah bertitik, tanggal, dan masa kerja), serta `PeriodHelper.kt` yang mendukung filter bulanan, tahunan, dan rentang tanggal khusus (**FR-60**).
- **Design System Natural dan Override Tema Material 3**: Pembaruan `Color.kt`, `Dimens.kt`, dan `Theme.kt` dengan palet *WarmCream*, *ForestGreen*, *WalnutBrown*, dan *BorderBeige* beserta *override* penuh token kontainer dan *outline* `LightColorScheme` agar dialog, *date picker*, *switch*, *dropdown*, dan *bottom sheet* bebas dari warna ungu default Material 3.
- **Penyimpanan Sesi Lokal dan Foto Karyawan**: Implementasi `TokenManager.kt` berbasis Preferences DataStore untuk menyimpan JWT *access/refresh token* serta profil Owner, dan `PhotoStorage.kt` untuk menyimpan foto profil karyawan terkompresi di penyimpanan privat `filesDir`.
- **Fondasi Networking REST API dan Interceptor JWT**: Implementasi `ApiConfig.kt` (`/api/v1/`), `ApiValues.kt`, envelope `ApiResponse`/`ErrorBody` pada `ApiResponses.kt`, `SafeApiCall.kt`, `AuthInterceptor.kt` (penyisipan *Bearer token*), serta `TokenAuthenticator.kt` (rotasi *refresh token* otomatis saat respons `401 Unauthorized`).
- **Komponen Input, Pemilih Pilihan, dan Kartu Reusable**: Pembuatan `FormComponents.kt` (`AppTextField`, `KelolaCutTextField`, `SearchField`, `DateField`, `DropdownField`, `KelolaCutFilterChip`, `PaymentMethodSelector`, `DropdownWithCustomField` dengan dukungan opsi kustom `Lainnya` serta kompatibilitas data lama pada mode Edit, dan `PhotoPickerField`), `CardComponents.kt` (`SummaryTotalCard`, `CategoryBreakdownCard`, `RecordCard`, `PeriodLabels`, `PeriodSelector`), serta `CommonComponents.kt` (`StatusChip`, `StateViews`, `ConfirmDialog`, `BarberAvatar`).
- **Navigasi Utama, App Bars, dan Menu Tambah Cepat**: Pembaruan definisi rute `Screen.kt`, pembuatan `NavigationComponents.kt` (`KelolaCutTopBar`, `KelolaCutBottomBar` dengan 5 slot navigasi utama, `PlusMenuSheet` dengan tepat 3 pintasan operasional sesuai **FR-59**, `MainScaffold`, dan `AuthLayout`), serta pembersihan 34 file placeholder `.gitkeep`.

📅 **Minggu 14 (30 Desember 2026)**

- **Layer Data Autentikasi Owner dan Polesan Layar Auth**: Implementasi DTO autentikasi pada `ApiRequests.kt` dan `ApiResponses.kt`, endpoint autentikasi pada `KelolaCutApiService.kt`, `AuthRepository.kt`, dan pembaruan `AuthViewModel.kt`, disertai perapihan `AuthLayout` (`NavigationComponents.kt`), `WelcomeScreen.kt`, `LoginScreen.kt`, dan `RegisterScreen.kt` dengan dukungan `.imePadding()` serta teks terlokalisasi penuh dari `strings.xml`.
- **Modul Dashboard dan Grafik Performa Pendapatan**: Implementasi DTO dashboard pada `ApiResponses.kt`, endpoint dashboard pada `KelolaCutApiService.kt`, `DashboardRepository.kt`, `DashboardViewModel.kt`, dan `DashboardScreen.kt` yang menampilkan header identitas Owner, `PeriodSelector`, kartu hero *Ringkasan Pemasukan*, grid *Pengeluaran* dan *Keuntungan Bersih*, kartu *Karyawan Aktif* dan *Total Barang* yang dapat diklik ke halaman masing-masing (**FR-57**), status pembayaran gaji, peringatan stok rendah, serta grafik batang *Performa Pendapatan*.
- **Modul Karyawan dan Riwayat Perubahan Gaji**: Implementasi layer domain dan data (`Barber.kt`, `BarberSalaryHistory.kt`, `BarberRepository.kt`, DTO karyawan pada `ApiRequests.kt` dan `ApiResponses.kt`, `BarberModels.kt`, endpoint karyawan pada `KelolaCutApiService.kt`, `BarberRepositoryImpl.kt`) beserta `BarberViewModel.kt`, `BarberScreen.kt` (kartu statistik 3 kolom dan daftar karyawan yang memuat foto, status, tanggal bergabung, serta **gaji berlaku** sesuai **FR-24**), `BarberDetailScreen.kt` (bebas duplikasi nominal gaji), `BarberFormScreen.kt`, `BarberSalaryHistoryScreen.kt` (aturan gaji efektif tanggal 1 bulan berikutnya), dan `BarberNavGraph.kt`.
- **Layer Data Pengeluaran dan Modul Inventaris**: Implementasi DTO keuangan dan inventaris pada `ApiRequests.kt` serta `ApiResponses.kt`, `ExpenseRepository.kt`, dan `InventoryRepository.kt` dengan endpoint pengeluaran dan inventaris terpusat pada `KelolaCutApiService.kt` untuk mendukung pencatatan barang dan pengeluaran otomatis dari pembelian stok.
- **Antarmuka Inventaris dan Pergerakan Stok Immutable**: Pembuatan `InventoryViewModel.kt`, `InventoryScreen.kt` (ringkasan 3 kolom `Jenis barang | Menipis | Habis` dan tombol aksi kompak), `InventoryDetailScreen.kt` dengan riwayat pergerakan stok *immutable* yang menandai pencatatan pengeluaran (**FR-35**) serta dialog *Stok Masuk/Keluar* berbasis pilihan alasan dan chip metode pembayaran, dan `InventoryFormScreen.kt` dengan *dropdown* kategori serta satuan barang (+ opsi `Lainnya`).

📅 **Minggu 15 (30 Desember 2026)**

- **Modul Manajemen Pemasukan**: Implementasi DTO pemasukan pada `ApiResponses.kt`, endpoint pemasukan pada `KelolaCutApiService.kt`, `IncomeRepository.kt`, `IncomeViewModel.kt`, `IncomeScreen.kt` (dilengkapi `PeriodSelector`, kartu hero total pemasukan, dan `CategoryBreakdownCard` berdasarkan sumber), serta `IncomeFormScreen.kt` menggunakan *dropdown* sumber pemasukan (+ `Lainnya`) dan chip metode pembayaran 1-tap.
- **Modul Manajemen Pengeluaran dan Proteksi FR-46**: Implementasi `ExpenseViewModel.kt`, `ExpenseScreen.kt` (kartu pintasan pembayaran gaji, proporsi kategori, dan filter kategori kompak di samping judul riwayat), serta `ExpenseFormScreen.kt` dengan *dropdown* kategori selaras endpoint `/expenses/categories` dan penegakan penuh **FR-46** (pengeluaran gaji tidak dapat diubah/dihapus; pengeluaran pembelian stok tidak dapat dihapus dan hanya mengizinkan perubahan pada nominal, tanggal, metode pembayaran, serta catatan).
- **Modul Pembayaran Gaji dan Riwayat Pembayaran**: Implementasi DTO pembayaran gaji pada `ApiRequests.kt` dan `ApiResponses.kt`, endpoint pembayaran gaji pada `KelolaCutApiService.kt`, `SalaryPaymentRepository.kt`, `SalaryViewModel.kt`, `SalaryScreen.kt` (banner aturan gaji, kartu ringkasan status pembayaran, dan dialog konfirmasi), serta `SalaryHistoryScreen.kt` yang bersifat *immutable* lengkap dengan pencarian nama karyawan dan filter periode (**FR-52**).
- **Modul Laporan Keuangan dan Grafik Arus Keuangan**: Implementasi DTO laporan pada `ApiResponses.kt`, endpoint laporan pada `KelolaCutApiService.kt`, `ReportRepository.kt`, `ReportViewModel.kt`, dan `ReportScreen.kt` dengan dukungan filter rentang tanggal khusus `start`–`end` (**FR-60**), sepasang kartu hero *Total Pemasukan* dan *Total Pengeluaran*, kartu *Keuntungan Bersih* dengan indikator *Margin %* aman pembagian nol, grafik batang berkelompok *Arus Keuangan* (Pemasukan vs Pengeluaran), serta kartu rincian pemasukan, pengeluaran, dan pembayaran gaji.
- **Modul Profil Owner (FR-20)**: Pembuatan `ProfileViewModel.kt` dan `ProfileScreen.kt` yang menampilkan kartu terpusat identitas Owner (avatar inisial, nama, label peran Owner, dan email), tombol *Keluar* dengan dialog konfirmasi logout, serta keterangan tanpa akun atau akses login karyawan sesuai **FR-20**.
- **Dependency Injection, Navigasi Utama, dan Dokumentasi Akhir**: Perangkaian seluruh *service* dan *repository* pada `AppContainer.kt`, penyediaan *factory* pada `AppViewModelProvider.kt`, integrasi seluruh rute fitur dan penanganan sesi kedaluwarsa pada `FinanceNavGraph.kt` serta `NavGraph.kt`, pembaruan aturan `.gitignore`, dan penyempurnaan dokumentasi proyek pada `README.md`.
