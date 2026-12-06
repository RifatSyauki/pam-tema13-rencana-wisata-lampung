package org.pam_tema13_rencana_wisata_lampung.project.platform

actual fun requestCurrentLocation(onResult: (String) -> Unit) {
    onResult("Fitur lokasi belum tersedia pada build iOS ini.")
}
