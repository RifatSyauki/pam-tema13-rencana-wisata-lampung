package org.pam_tema13_rencana_wisata_lampung.project.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface GeminiSuggestionState {
    data object Idle : GeminiSuggestionState
    data object Loading : GeminiSuggestionState
    data class Success(val suggestion: TripSuggestion) : GeminiSuggestionState
    data class Error(val message: String) : GeminiSuggestionState
}

class GeminiSuggestionViewModel(
    private val repository: GeminiSuggestionRepository = GeminiSuggestionRepository(),
) : ViewModel() {
    private val _state = MutableStateFlow<GeminiSuggestionState>(GeminiSuggestionState.Idle)
    val state: StateFlow<GeminiSuggestionState> = _state

    fun generate() {
        viewModelScope.launch {
            _state.value = GeminiSuggestionState.Loading
            _state.value = try {
                GeminiSuggestionState.Success(repository.suggest())
            } catch (exception: Exception) {
                GeminiSuggestionState.Error(exception.message ?: "Saran AI tidak dapat dibuat.")
            }
        }
    }

    fun dismiss() {
        _state.value = GeminiSuggestionState.Idle
    }
}
