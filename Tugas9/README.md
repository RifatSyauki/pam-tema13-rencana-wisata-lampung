# Rencana Wisata Lampung

Proyek kelompok Kotlin Multiplatform dengan Compose Multiplatform untuk tema **Rencana Wisata Lampung**. Aplikasi menampilkan nama tema, platform yang digunakan, dan identitas anggota di bagian Tentang.

## Checkpoint P9
Gemini menghasilkan satu saran JSON sesuai skema; pengguna dapat mengedit, meneruskan ke form, atau mengabaikan. Android membaca `GEMINI_API_KEY` dari `local.properties` (file ini di-ignore), desktop membaca environment variable `GEMINI_API_KEY`. Jangan commit kunci. Kunci yang ditanam di aplikasi klien tetap dapat diekstrak; gunakan backend untuk distribusi publik.

Pembagian kerja aktual belum tersedia di repo; lengkapi bersama kelompok.

Validasi API membutuhkan kunci Gemini dan jaringan; belum dijalankan.

## Anggota

| Nama                    | NIM       |
|-------------------------|-----------|
| Syuhada Rantisi (Ketua) | 122140092 |
| M. Rif'at Syauki        | 124140138 |
| Akhdan Arif Prayoga     | 122140099 |
| Muhammad Refah Alfarabi | 124140216 |

## Menjalankan aplikasi

- Android: `./gradlew :androidApp:assembleDebug`, lalu jalankan melalui Android Studio atau perangkat Android.
- Desktop: `./gradlew :desktopApp:run`.
- iOS: buka folder `iosApp` di Xcode dan jalankan aplikasi pada simulator atau perangkat.

Kode antarmuka bersama berada di `shared/src/commonMain`, dengan implementasi platform di masing-masing source set.

## Pengujian

- Desktop: `./gradlew :shared:jvmTest`
- Android: `./gradlew :shared:testAndroidHostTest`
- iOS: `./gradlew :shared:iosSimulatorArm64Test`

## Tangkapan layar

Screenshot khusus P9 belum diambil. `screenshots/ScreenshotAnggota.png` adalah screenshot lama P2, bukan bukti checkpoint ini.
