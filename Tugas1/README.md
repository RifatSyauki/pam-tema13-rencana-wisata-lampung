# Rencana Wisata Lampung

Proyek kelompok Kotlin Multiplatform yang dibuat menggunakan template Compose Multiplatform. Tema aplikasi adalah **Rencana Wisata Lampung**. Aplikasi menampilkan nama tema, platform yang sedang digunakan, dan identitas anggota pada bagian Tentang.

## Anggota kelompok

| Nama | NIM |
|---|---|
| Syuhada Rantisi (Ketua) | 122140092 |
| M. Rif'at Syauki | 124140138 |
| Akhdan Arif Prayoga | 122140099 |
| Muhammad Refah Alfarabi | 124140216 |

## Menjalankan aplikasi

- Android: `./gradlew :androidApp:assembleDebug`, lalu jalankan melalui Android Studio atau perangkat Android.
- Desktop: `./gradlew :desktopApp:run`.
- iOS: buka folder `iosApp` di Xcode dan jalankan pada simulator atau perangkat.

Kode antarmuka bersama berada di `shared/src/commonMain`, dengan implementasi platform di source set masing-masing.

## Pengujian

- Desktop: `./gradlew :shared:jvmTest`
- Android host: `./gradlew :shared:testAndroidHostTest`
- iOS Simulator: `./gradlew :shared:iosSimulatorArm64Test`

## Tangkapan layar

Tampilan aplikasi pada emulator Android:

![Tampilan Rencana Wisata Lampung di Android](screenshots/ScreenshotAnggota.png)
