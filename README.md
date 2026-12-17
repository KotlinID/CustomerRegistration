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
- Layar sukses berisi ringkasan data
- State form bertahan saat rotasi layar (`rememberSaveable`)

## Tech Stack

| Komponen        | Versi                        |
|-----------------|------------------------------|
| Android Gradle Plugin | 9.5.3                  |
| Kotlin          | 2.2.10                       |
| Compose BOM     | 2026.02.01 (Material 3)      |
| Gradle          | 9.6.0 (wrapper)              |
| minSdk / targetSdk | 35 / 37                   |

## Menjalankan

1. Buka folder proyek di **Android Studio**.
2. Tunggu Gradle sync selesai.
3. Jalankan konfigurasi **app** ke emulator atau perangkat (Android 15+).

Atau lewat terminal:

```bash
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

## Struktur Proyek

```
app/src/main/java/id/my/jvm/customerregistration
├── MainActivity.kt
├── data/
│   └── CustomerForm.kt            # model form, data wilayah, validasi per langkah
└── ui/
    ├── components/
    │   └── FormComponents.kt      # text field, dropdown, date picker, dll.
    ├── registration/
    │   ├── RegistrationScreen.kt  # navigasi langkah + indikator progres
    │   ├── RegistrationSteps.kt   # isi langkah 1–3
    │   └── SuccessScreen.kt       # ringkasan setelah daftar
    └── theme/
        └── Theme.kt               # Material 3 color scheme
docs/
├── Tutorial-Pendaftaran-Customer-Jetpack-Compose.pdf
├── make_pdf.py                    # generator PDF tutorial
└── screenshots/
```

## Tutorial

Panduan step by step membuat aplikasi ini dari nol tersedia di
[`docs/Tutorial-Pendaftaran-Customer-Jetpack-Compose.pdf`](docs/Tutorial-Pendaftaran-Customer-Jetpack-Compose.pdf).

| Langkah 1 | Langkah 2 | Langkah 3 | Sukses |
|:---:|:---:|:---:|:---:|
| ![Langkah 1](docs/screenshots/04_step1_filled.png) | ![Langkah 2](docs/screenshots/07_step2_filled.png) | ![Langkah 3](docs/screenshots/08_step3_filled.png) | ![Sukses](docs/screenshots/11_success_bottom.png) |

## Lisensi

[MIT](LICENSE)
