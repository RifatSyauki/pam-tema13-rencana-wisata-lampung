package org.pam_tema13_rencana_wisata_lampung.project.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.pam_tema13_rencana_wisata_lampung.project.model.RencanaWisata
import org.pam_tema13_rencana_wisata_lampung.project.model.StatusRencana

/** Kontrak sumber data utama aplikasi. */
interface SumberRencanaWisata {
    suspend fun ambilSemua(): List<RencanaWisata>
    fun amatiPerubahanStatus(): Flow<StatusRencana>
}

/** Sumber data palsu minggu 2: simulasi jaringan dengan jeda dan emisi status. */
class SumberRencanaWisataPalsu(
    private val jedaMillis: Long = 500,
    private val data: List<RencanaWisata> = DummyData.daftarRencana,
    private val perubahanStatus: List<StatusRencana> = listOf(
        StatusRencana.Direncanakan,
        StatusRencana.Berlangsung,
        StatusRencana.Selesai,
    ),
) : SumberRencanaWisata {
    override suspend fun ambilSemua(): List<RencanaWisata> {
        delay(jedaMillis)
        return data
    }

    override fun amatiPerubahanStatus(): Flow<StatusRencana> = flow {
        perubahanStatus.forEach { status ->
            delay(jedaMillis)
            emit(status)
        }
    }
}
