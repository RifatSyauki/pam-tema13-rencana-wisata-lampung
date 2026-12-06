package org.pam_tema13_rencana_wisata_lampung.project

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.pam_tema13_rencana_wisata_lampung.project.data.DestinasiRepository
import org.pam_tema13_rencana_wisata_lampung.project.data.KtorDestinasiRepository
import org.pam_tema13_rencana_wisata_lampung.project.model.DestinasiWisata

sealed interface DestinasiUiState {
    data object Loading : DestinasiUiState
    data class Success(val destinations: List<DestinasiWisata>) : DestinasiUiState
    data class Error(val message: String) : DestinasiUiState
}

class DestinasiViewModel(
    private val repository: DestinasiRepository = KtorDestinasiRepository(),
) : ViewModel() {
    private val _uiState = MutableStateFlow<DestinasiUiState>(DestinasiUiState.Loading)
    val uiState: StateFlow<DestinasiUiState> = _uiState

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = DestinasiUiState.Loading
            _uiState.value = try {
                DestinasiUiState.Success(repository.getDestinations())
            } catch (exception: Exception) {
                DestinasiUiState.Error(exception.message ?: "Destinasi gagal dimuat.")
            }
        }
    }
}
