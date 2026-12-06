# Rencana Wisata Lampung

Proyek kelompok Kotlin Multiplatform dengan Compose Multiplatform untuk tema **Rencana Wisata Lampung**. Aplikasi menampilkan nama tema, platform yang digunakan, dan identitas anggota di bagian Tentang.

## Checkpoint P7
SQLDelight menyimpan rencana dan draft form. Skema ada di `shared/src/commonMain/sqldelight/.../Plan.sq`; driver menggunakan Android SQLite, SQLite JDBC untuk desktop, dan Native SQLite untuk iOS. Android menginisialisasi context database di `MainActivity`.

Pembagian kerja aktual belum tersedia di repo; lengkapi bersama kelompok.

Validasi JVM: `./gradlew --no-configuration-cache :shared:compileKotlinJvm :shared:jvmTest` (task generate SQLDelight belum selesai dalam batas waktu pada mesin ini).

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

Screenshot khusus P7 belum diambil. `screenshots/ScreenshotAnggota.png` adalah screenshot lama P2, bukan bukti checkpoint ini.
