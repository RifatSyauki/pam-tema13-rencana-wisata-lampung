package org.pam_tema13_rencana_wisata_lampung.project.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import org.pam_tema13_rencana_wisata_lampung.project.model.RencanaWisata
import org.pam_tema13_rencana_wisata_lampung.project.model.StatusRencana

interface SumberRencanaWisata {
    suspend fun ambilSemua(): List<RencanaWisata>
    fun amatiPerubahanStatus(): Flow<StatusRencana>
    fun amatiRencana(): Flow<List<RencanaWisata>>
    fun tambah(rencana: RencanaWisata)
}

class SumberRencanaWisataPalsu(
    private val jedaMillis: Long = 500,
    data: List<RencanaWisata>? = null,
    private val perubahanStatus: List<StatusRencana> = listOf(
        StatusRencana.Direncanakan,
        StatusRencana.Berlangsung,
        StatusRencana.Selesai,
    ),
) : SumberRencanaWisata {
    private val daftarMutable = data?.toMutableList() ?: DummyData.daftarRencana.toMutableList()
    private val state = MutableStateFlow(daftarMutable.toList())

    override suspend fun ambilSemua(): List<RencanaWisata> {
        delay(jedaMillis)
        return state.value
    }

    override fun amatiRencana(): Flow<List<RencanaWisata>> = state

    override fun tambah(rencana: RencanaWisata) {
        require(daftarMutable.none { it.id == rencana.id }) { "ID rencana ${rencana.id} sudah digunakan." }
        daftarMutable += rencana
        state.value = daftarMutable.toList()
    }

    override fun amatiPerubahanStatus(): Flow<StatusRencana> = flow {
        perubahanStatus.forEach { status ->
            delay(jedaMillis)
            emit(status)
        }
    }
}
