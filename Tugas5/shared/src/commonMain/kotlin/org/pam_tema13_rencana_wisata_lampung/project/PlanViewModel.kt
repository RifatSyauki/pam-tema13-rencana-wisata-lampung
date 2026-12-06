package org.pam_tema13_rencana_wisata_lampung.project

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.pam_tema13_rencana_wisata_lampung.project.data.DummyData
import org.pam_tema13_rencana_wisata_lampung.project.model.RencanaWisata
import org.pam_tema13_rencana_wisata_lampung.project.model.StatusRencana

data class PlanUiState(
    val plans: List<RencanaWisata> = DummyData.daftarRencana,
    val title: String = "",
    val date: String = "",
    val destination: String = "",
    val note: String = "",
    val formVisible: Boolean = false,
    val validationMessage: String? = null,
)

class PlanViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(PlanUiState())
    val uiState: StateFlow<PlanUiState> = _uiState

    fun showForm() {
        _uiState.value = _uiState.value.copy(formVisible = true, validationMessage = null)
    }

    fun hideForm() {
        _uiState.value = _uiState.value.copy(formVisible = false, validationMessage = null)
    }

    fun updateTitle(value: String) = updateForm { copy(title = value, validationMessage = null) }
    fun updateDate(value: String) = updateForm { copy(date = value, validationMessage = null) }
    fun updateDestination(value: String) = updateForm { copy(destination = value, validationMessage = null) }
    fun updateNote(value: String) = updateForm { copy(note = value, validationMessage = null) }

    fun addPlan(): Boolean {
        val state = _uiState.value
        val title = state.title.trim()
        val date = state.date.trim()
        val destinationName = state.destination.trim()
        val destination = DummyData.daftarDestinasi.firstOrNull {
            it.namaLokasi.equals(destinationName, ignoreCase = true)
        }

        if (title.isBlank() || !date.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) || destination == null) {
            _uiState.value = state.copy(
                validationMessage = "Isi judul, tanggal YYYY-MM-DD, dan nama destinasi yang tersedia.",
            )
            return false
        }

        val nextId = (state.plans.maxOfOrNull(RencanaWisata::id) ?: 0) + 1
        _uiState.value = state.copy(
            plans = listOf(
                RencanaWisata(
                    id = nextId,
                    judul = title,
                    tanggal = date,
                    destinasi = destination,
                    catatan = state.note.trim().ifBlank { null },
                    status = StatusRencana.Direncanakan,
                ),
            ) + state.plans,
            title = "",
            date = "",
            destination = "",
            note = "",
            formVisible = false,
            validationMessage = null,
        )
        return true
    }

    private inline fun updateForm(transform: PlanUiState.() -> PlanUiState) {
        _uiState.value = _uiState.value.transform()
    }
}
