package com.example.acips.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.acips.data.model.DocumentModel
import com.example.acips.data.model.DocumentStatus
import com.example.acips.data.model.DocumentType
import com.example.acips.data.remote.AcipsRepository
import com.example.acips.data.remote.dto.toDocumentModel
import com.example.acips.service.EligibilityEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChecklistDocumentUi(
    val type: DocumentType,
    val status: DocumentStatus,
    val detail: String
)

data class ChecklistUiState(
    val programId: String = "",
    val programName: String = "",
    val documents: List<ChecklistDocumentUi> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ChecklistViewModel @Inject constructor(
    private val repository: AcipsRepository,
    private val eligibilityEngine: EligibilityEngine
) : ViewModel() {

    private val _state = MutableStateFlow(ChecklistUiState())
    val state: StateFlow<ChecklistUiState> = _state.asStateFlow()

    fun load(programId: String) {
        if (_state.value.programId == programId && (_state.value.documents.isNotEmpty() || !_state.value.isLoading)) {
            return
        }

        viewModelScope.launch {
            _state.value = ChecklistUiState(programId = programId, isLoading = true)
            try {
                val program = eligibilityEngine.getProgramById(programId)
                if (program == null) {
                    _state.value = ChecklistUiState(
                        programId = programId,
                        isLoading = false,
                        error = "No se encontro el programa."
                    )
                    return@launch
                }

                val uploadedDocs = repository.misDocumentos().documentos.mapIndexedNotNull { index, dto ->
                    dto.toDocumentModel(index)
                }

                val checklist = program.documentosRequeridos.mapNotNull { key ->
                    val type = DocumentType.entries.firstOrNull { it.key == key } ?: return@mapNotNull null
                    val uploaded = uploadedDocs.firstOrNull { it.type == type }
                    ChecklistDocumentUi(
                        type = type,
                        status = uploaded?.status ?: DocumentStatus.PENDING,
                        detail = uploaded.toChecklistDetail()
                    )
                }

                _state.value = ChecklistUiState(
                    programId = programId,
                    programName = program.nombre,
                    documents = checklist,
                    isLoading = false
                )
            } catch (_: Exception) {
                _state.value = ChecklistUiState(
                    programId = programId,
                    isLoading = false,
                    error = "No se pudieron cargar los documentos."
                )
            }
        }
    }
}

private fun DocumentModel?.toChecklistDetail(): String {
    if (this == null) return "Aun no se ha subido"

    return when (status) {
        DocumentStatus.VALID -> notes ?: "Documento validado"
        DocumentStatus.WARNING -> notes ?: "Documento por revisar"
        DocumentStatus.ERROR -> notes ?: "Documento con observaciones"
        DocumentStatus.PENDING -> "Aun no se ha subido"
    }
}
