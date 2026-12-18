# Customer Registration

Aplikasi Android untuk **pendaftaran customer**, dibangun dengan **Kotlin + Jetpack Compose (Material 3)**.
Saat ini **UI only**: data belum dikirim ke server. Backend-nya sudah disiapkan di
[customer-api](https://github.com/hendisantika/customer-api) (Spring Boot Kotlin + PostgreSQL, Swagger:
https://customers.jvm.my.id/swagger-ui).

## Fitur

- Form pendaftaran **3 langkah** dengan indikator progres:
  1. **Data Pribadi**: nama lengkap, NIK (16 digit), tempat & tanggal lahir (date picker), jenis kelamin
  2. **Kontak & Alamat**: email, nomor HP, alamat, provinsi & kota (dropdown bertingkat), kode pos
  3. **Akun**: username, password + konfirmasi (show/hide), persetujuan syarat & ketentuan, newsletter
- Validasi per langkah dengan pesan error di bawah field
- Layar sukses berisi ringkasan data customer yang tersimpan
- State form bertahan saat rotasi layar **dan** process death (`ViewModel` + `SavedStateHandle`; password sengaja tidak disimpan)
- Pesan gagal submit (mis. username sudah dipakai) lewat Snackbar
- Dua flavor: **dev** (badge DEV, `BASE_URL` ke backend lokal) dan **prod**

## Tech Stack

| Komponen        | Versi                        |
|-----------------|------------------------------|
| Android Gradle Plugin | 9.5.3                  |
| Kotlin          | 2.5.0                        |
| Compose BOM     | 2026.12.00 (Material 3)      |
| Lifecycle (ViewModel, StateFlow) | 2.11.1      |
| Navigation Compose (type-safe) | 2.10.2        |
| Hilt            | 2.61 (KSP 2.3.16)            |
| Gradle          | 9.9.4 (wrapper)              |
| minSdk / targetSdk | 35 / 37                   |

## Menjalankan

1. Buka folder proyek di **Android Studio**.
2. Tunggu Gradle sync selesai.
3. Jalankan konfigurasi **app** ke emulator atau perangkat (Android 15+).

Atau lewat terminal:

```bash
./gradlew assembleDebug                        # build dev & prod
./gradlew testDevDebugUnitTest                 # unit test
# APK: app/build/outputs/apk/dev/debug/app-dev-debug.apk
#      app/build/outputs/apk/prod/debug/app-prod-debug.apk
```

| Flavor | applicationId | Nama aplikasi | `BASE_URL` |
|--------|---------------|---------------|------------|
| dev    | `id.my.jvm.customerregistration.dev` | Pendaftaran Customer (Dev) | `http://10.0.2.2:8080/` |
| prod   | `id.my.jvm.customerregistration`     | Pendaftaran Customer       | `https://customers.jvm.my.id/` |

Kedua flavor bisa terpasang bersamaan di satu perangkat.

## Struktur Proyek

```
app/src/main/java/id/my/jvm/customerregistration
├── App.kt                           # @HiltAndroidApp
├── MainActivity.kt                  # @AndroidEntryPoint, memanggil AppNavHost
├── di/
│   └── RepositoryModule.kt          # @Binds interface domain -> implementasi data
├── domain/                          # Kotlin murni, tanpa dependency Android
│   ├── model/                       # CustomerForm, Customer, AppResult/AppError
│   ├── repository/                  # CustomerRepository, RegionRepository (interface)
│   └── validation/
│       └── CustomerFormValidator.kt # validasi per langkah
├── data/
│   └── repository/                  # FakeCustomerRepository, FakeRegionRepository
└── ui/
    ├── components/                  # FormComponents, EnvironmentBadge
    ├── navigation/
    │   ├── Routes.kt                # route @Serializable (type-safe)
    │   └── AppNavHost.kt            # nested graph + shared ViewModel
    ├── registration/                # RegistrationViewModel, UiState, Route/Screen, Steps
    ├── success/                     # SuccessViewModel (toRoute), SuccessUiState, SuccessScreen
    └── theme/
docs/
├── Tutorial-Pendaftaran-Customer-Jetpack-Compose.pdf
├── make_pdf.py                    # generator PDF tutorial
└── screenshots/
```

## Sesi 2: State Management, Navigation & Android Architecture

Materi Sesi 2 diterapkan di branch **`sesi-2`**, terpisah dari `main`, supaya kondisi
*before* dan *after* bisa dibandingkan:

- **Before**: tag [`sesi-1`](https://github.com/KotlinID/CustomerRegistration/tree/sesi-1), yaitu UI only dengan state di `rememberSaveable`
- **After**: branch [`sesi-2`](https://github.com/KotlinID/CustomerRegistration/tree/sesi-2)
- **Seluruh perubahan**: [`sesi-1...sesi-2`](https://github.com/KotlinID/CustomerRegistration/compare/sesi-1...sesi-2)

Satu commit per langkah, sehingga tiap konsep bisa dipelajari lewat diff-nya sendiri:

| # | Langkah | Konsep Sesi 2 | Issue |
|---|---------|---------------|-------|
| 0 | CI berjalan di branch `sesi-*` | – | #7 |
| 1 | `RegistrationViewModel` + `StateFlow<RegistrationUiState>`, pola Route/Screen, `SavedStateHandle` | State hoisting, UDF, survive process death | #8 |
| 2 | Layer `domain` & `data`, `Repository`, `AppResult`, DI manual (`AppContainer`) | Clean Architecture, error handling | #9 |
| 3 | Navigation Compose type-safe, nested graph `RegistrationGraph`, ViewModel bersama, `Success(customerId)` + `toRoute()` | Navigation, event sekali jalan via state | #10 |
| 4 | Hilt menggantikan `AppContainer` (`@HiltViewModel`, `@Binds`, `hiltViewModel(parentEntry)`) | Dependency Injection | #11 |
| 5 | Flavor `dev`/`prod`, `BuildConfig.BASE_URL`, badge DEV | Build variants | #12 |
| 6 | Dokumentasi ini | – | #13 |

Perbandingan ringkas:

| Aspek | Before (`sesi-1`) | After (`sesi-2`) |
|-------|-------------------|------------------|
| State | `rememberSaveable` di composable | `StateFlow` di `ViewModel`, composable stateless |
| Process death | Hilang | Form dipulihkan dari `SavedStateHandle` |
| Pindah langkah | `AnimatedContent` + indeks step | Destination navigasi + back stack |
| Layar sukses | Menerima `CustomerForm` langsung | Menerima `customerId`, data diambil dari repository |
| Validasi | Bercampur dengan model data | `CustomerFormValidator` di layer domain (unit test tanpa Android) |
| Dependency | Dibuat langsung | Diinjeksi Hilt lewat interface |
| Environment | Satu build | Flavor dev & prod |
| Unit test | 0 | 19 (validator, ViewModel, repository) |

Repository masih *fake* (in-memory, latensi 1,5 detik). Implementasi `CustomerRepository` yang
memanggil [customer-api](https://github.com/hendisantika/customer-api) cukup didaftarkan di
`RepositoryModule` tanpa mengubah ViewModel (materi Sesi 3).

## Tutorial

Panduan step by step membuat aplikasi ini dari nol tersedia di
[`docs/Tutorial-Pendaftaran-Customer-Jetpack-Compose.pdf`](docs/Tutorial-Pendaftaran-Customer-Jetpack-Compose.pdf).

| Langkah 1 | Langkah 2 | Langkah 3 | Sukses |
|:---:|:---:|:---:|:---:|
| ![Langkah 1](docs/screenshots/04_step1_filled.png) | ![Langkah 2](docs/screenshots/07_step2_filled.png) | ![Langkah 3](docs/screenshots/08_step3_filled.png) | ![Sukses](docs/screenshots/11_success_bottom.png) |

## Lisensi

[MIT](LICENSE)
