package org.pam_tema13_rencana_wisata_lampung.project.viewmodel

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.pam_tema13_rencana_wisata_lampung.project.data.DummyData
import org.pam_tema13_rencana_wisata_lampung.project.data.SumberRencanaWisata
import org.pam_tema13_rencana_wisata_lampung.project.model.RencanaWisata
import org.pam_tema13_rencana_wisata_lampung.project.model.StatusRencana

data class FormRencanaUiState(
    val judul: String = "",
    val tanggal: String = "",
    val destinasiId: Int? = null,
    val catatan: String = "",
    val error: String? = null,
    val berhasilDisimpan: Boolean = false,
) {
    val isValid: Boolean
        get() = judul.isNotBlank() && tanggal.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) && destinasiId != null
}

class FormRencanaViewModel(
    private val sumber: SumberRencanaWisata,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
) {
    private val _uiState = MutableStateFlow(FormRencanaUiState())
    val uiState: StateFlow<FormRencanaUiState> = _uiState.asStateFlow()

    fun ubahJudul(value: String) { _uiState.value = _uiState.value.copy(judul = value, error = null) }
    fun ubahTanggal(value: String) { _uiState.value = _uiState.value.copy(tanggal = value, error = null) }
    fun ubahDestinasi(value: Int?) { _uiState.value = _uiState.value.copy(destinasiId = value, error = null) }
    fun ubahCatatan(value: String) { _uiState.value = _uiState.value.copy(catatan = value, error = null) }

    fun simpan() {
        val state = _uiState.value
        if (!state.isValid) {
            _uiState.value = state.copy(error = "Isi judul, tanggal (YYYY-MM-DD), dan pilih destinasi.")
            return
        }
        val destinasi = DummyData.daftarDestinasi.firstOrNull { it.id == state.destinasiId }
        if (destinasi == null) {
            _uiState.value = state.copy(error = "Destinasi tidak ditemukan.")
            return
        }
        scope.launch {
            val id = (sumber.ambilSemua().maxOfOrNull { it.id } ?: 0) + 1
            sumber.tambah(
                RencanaWisata(
                    id = id,
                    judul = state.judul.trim(),
                    tanggal = state.tanggal,
                    destinasi = destinasi,
                    catatan = state.catatan.trim().ifBlank { null },
                    status = StatusRencana.Direncanakan,
                ),
            )
            _uiState.value = state.copy(berhasilDisimpan = true, error = null)
        }
    }

    fun tutup() { scope.cancel() }
}
