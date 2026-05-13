package com.example.acips.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.acips.data.model.Tramite
import com.example.acips.data.remote.AcipsRepository
import com.example.acips.data.remote.dto.toTramite
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TramiteUiState(
    val tramites: List<Tramite> = emptyList(),
    val selectedTramite: Tramite? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class TramiteViewModel @Inject constructor(
    private val repository: AcipsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(TramiteUiState())
    val state: StateFlow<TramiteUiState> = _state.asStateFlow()

    private var selectedTramiteId: String? = null

    init {
        loadTramites()
    }

    fun loadTramites() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            _state.value = TramiteUiState()
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                val tramites = repository.misTramitesVirtuales().tramitesVirtuales
                    .mapIndexed { index, dto -> dto.toTramite(index) }
                    .sortedByDescending { it.fechaActualizacion }

                _state.value = TramiteUiState(
                    tramites = tramites,
                    selectedTramite = selectedTramiteId?.let { id -> tramites.find { it.id == id } },
                    isLoading = false
                )
            } catch (_: Exception) {
                _state.value = TramiteUiState(
                    tramites = emptyList(),
                    selectedTramite = null,
                    isLoading = false,
                    error = "No se pudieron cargar tus tramites."
                )
            }
        }
    }

    fun selectTramite(tramiteId: String) {
        selectedTramiteId = tramiteId
        _state.value = _state.value.copy(
            selectedTramite = _state.value.tramites.find { it.id == tramiteId }
        )
    }

    fun clearSelection() {
        selectedTramiteId = null
        _state.value = _state.value.copy(selectedTramite = null)
    }
}
