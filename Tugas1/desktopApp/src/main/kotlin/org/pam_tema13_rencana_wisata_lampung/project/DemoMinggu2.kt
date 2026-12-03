package org.pam_tema13_rencana_wisata_lampung.project

import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.collect
import org.pam_tema13_rencana_wisata_lampung.project.data.SumberRencanaWisataPalsu
import org.pam_tema13_rencana_wisata_lampung.project.model.StatusRencana

/** Demo terminal minggu 2; jalankan dengan ./gradlew :desktopApp:runMinggu2Demo */
fun main() = runBlocking {
    val sumber = SumberRencanaWisataPalsu()
    println("Rencana wisata (${sumber.ambilSemua().size} data)")
    sumber.amatiPerubahanStatus().collect { status ->
        println("Status berubah: ${status.labelKonsol()}")
    }
}

private fun StatusRencana.labelKonsol(): String = when (this) {
    StatusRencana.Direncanakan -> "Direncanakan"
    StatusRencana.Berlangsung -> "Berlangsung"
    StatusRencana.Selesai -> "Selesai"
}
