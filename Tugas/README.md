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

## Pertemuan 2 — model dan sumber data palsu

Model utama `RencanaWisata` dan `DestinasiWisata` serta sealed class `StatusRencana` berada di `shared/src/commonMain/.../model/RencanaWisata.kt`. `SumberRencanaWisataPalsu` memberi jeda saat mengambil data dan mengirim perubahan status melalui `Flow`.

Demo konsol dapat dijalankan dari direktori proyek dengan `./gradlew :desktopApp:runMinggu2Demo`. Contoh keluaran:

```text
Rencana wisata (3 data)
Status berubah: Direncanakan
Status berubah: Berlangsung
Status berubah: Selesai
```

Kontribusi minggu ini (usulan, konfirmasi kelompok): M. Rif'at Syauki — model dan sumber data; Syuhada Rantisi — tema/UI; Akhdan Arif Prayoga — data destinasi; Muhammad Refah Alfarabi — demo dan dokumentasi.

## Pertemuan 3 — layar daftar

`DaftarRencanaScreen` menyajikan kartu rencana menggunakan `LazyColumn`, label status dari sealed class, pengurutan tanggal terbaru lebih dahulu, dan FAB tambah. FAB membuka form di checkpoint berikutnya.

Screenshot Android/desktop untuk checkpoint ini perlu diambil saat aplikasi dijalankan dan ditambahkan pada folder `screenshots/`.

## Pertemuan 4 — form dan ViewModel

Form memakai `KolomTeks` stateless. `FormRencanaViewModel` mengelola `FormRencanaUiState` melalui `StateFlow`, menyimpan hanya isian valid, dan memasukkan rencana baru ke sumber palsu. Daftar mengamati `Flow` sumber data sehingga item baru tampil sesudah disimpan.

Screenshot form dan daftar setelah penyimpanan perlu diambil saat demo.

## Pengujian

- Desktop: `./gradlew :shared:jvmTest`
- Android host: `./gradlew :shared:testAndroidHostTest`
- iOS Simulator: `./gradlew :shared:iosSimulatorArm64Test`

## Tangkapan layar

Tampilan aplikasi pada emulator Android:

![Tampilan Rencana Wisata Lampung di Android](screenshots/ScreenshotAnggota.png)
