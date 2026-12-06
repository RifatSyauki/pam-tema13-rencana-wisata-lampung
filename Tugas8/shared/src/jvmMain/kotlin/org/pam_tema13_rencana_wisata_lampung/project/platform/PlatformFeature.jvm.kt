package org.pam_tema13_rencana_wisata_lampung.project.platform

actual fun requestCurrentLocation(onResult: (String) -> Unit) {
    onResult("Lokasi perangkat tidak tersedia pada desktop. Aplikasi tetap berfungsi.")
}
