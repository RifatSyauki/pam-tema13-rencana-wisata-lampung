package org.pam_tema13_rencana_wisata_lampung.project

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.pam_tema13_rencana_wisata_lampung.project.data.SumberRencanaWisataPalsu
import org.pam_tema13_rencana_wisata_lampung.project.model.StatusRencana

class SharedCommonTest {
    @Test
    fun sumberPalsuMengembalikanRencanaDanPerubahanStatus() = runBlocking {
        val sumber = SumberRencanaWisataPalsu(jedaMillis = 0)
        assertEquals(3, sumber.ambilSemua().size)
        assertEquals(
            listOf(StatusRencana.Direncanakan, StatusRencana.Berlangsung, StatusRencana.Selesai),
            sumber.amatiPerubahanStatus().toList(),
        )
    }
}
