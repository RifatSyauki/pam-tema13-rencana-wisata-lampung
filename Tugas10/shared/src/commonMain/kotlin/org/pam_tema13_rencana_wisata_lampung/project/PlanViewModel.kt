package org.pam_tema13_rencana_wisata_lampung.project

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.pam_tema13_rencana_wisata_lampung.project.data.DummyData
import org.pam_tema13_rencana_wisata_lampung.project.database.PlanStorage
import org.pam_tema13_rencana_wisata_lampung.project.database.SavedPlanDraft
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

class PlanViewModel(private val storage: PlanStorage = PlanStorage()) : ViewModel() {
    private val initialPlans = storage.loadPlans().ifEmpty {
        DummyData.daftarRencana.also { plans -> plans.forEach(storage::savePlan) }
    }
    private val savedDraft = storage.loadDraft()
    private val _uiState = MutableStateFlow(
        PlanUiState(
            plans = initialPlans,
            title = savedDraft?.title.orEmpty(),
            date = savedDraft?.date.orEmpty(),
            destination = savedDraft?.destination.orEmpty(),
            note = savedDraft?.note.orEmpty(),
        ),
    )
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

        val validationError = PlanValidation.validate(title, date, destination != null)
        if (validationError != null) {
            val message = when (validationError) {
                PlanValidationError.TITLE_REQUIRED -> "Judul rencana wajib diisi."
                PlanValidationError.DATE_INVALID -> "Tanggal harus valid dengan format YYYY-MM-DD."
                PlanValidationError.DESTINATION_REQUIRED -> "Pilih salah satu destinasi yang tersedia."
            }
            _uiState.value = state.copy(validationMessage = message)
            return false
        }

        val validDestination = requireNotNull(destination)
        val nextId = (state.plans.maxOfOrNull(RencanaWisata::id) ?: 0) + 1
        val newPlan = RencanaWisata(
            id = nextId,
            judul = title,
            tanggal = date,
            destinasi = validDestination,
            catatan = state.note.trim().ifBlank { null },
            status = StatusRencana.Direncanakan,
        )
        storage.savePlan(newPlan)
        storage.clearDraft()
        _uiState.value = state.copy(
            plans = listOf(newPlan) + state.plans,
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
        val updated = _uiState.value.transform()
        _uiState.value = updated
        storage.saveDraft(
            SavedPlanDraft(
                title = updated.title,
                date = updated.date,
                destination = updated.destination,
                note = updated.note,
            ),
        )
    }
}
