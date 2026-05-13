package com.example.acips.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.acips.data.model.DocumentModel
import com.example.acips.data.model.DocumentStatus
import com.example.acips.data.remote.AcipsRepository
import com.example.acips.data.remote.dto.toDocumentModel
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WalletUiState(
    val documents: List<DocumentModel> = emptyList(),
    val filterStatus: DocumentStatus? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class WalletViewModel @Inject constructor(
    private val repository: AcipsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(WalletUiState())
    val state: StateFlow<WalletUiState> = _state.asStateFlow()

    init {
        loadDocuments()
    }

    fun loadDocuments() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            _state.value = _state.value.copy(documents = emptyList(), isLoading = false)
            return
        }
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                val response = repository.misDocumentos()
                _state.value = _state.value.copy(
                    documents = response.documentos.mapIndexedNotNull { i, dto -> dto.toDocumentModel(i) },
                    isLoading = false
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, error = "No se pudieron cargar los documentos")
            }
        }
    }

    fun setFilter(status: DocumentStatus?) {
        _state.value = _state.value.copy(filterStatus = status)
    }

    fun updateDocumentStatus(docId: String, status: DocumentStatus) {
        _state.value = _state.value.copy(
            documents = _state.value.documents.map {
                if (it.id == docId) it.copy(status = status, lastValidated = System.currentTimeMillis())
                else it
            }
        )
    }

    fun deleteDocument(docId: String) {
        viewModelScope.launch {
            try {
                repository.eliminarDocumento(docId)
                _state.value = _state.value.copy(
                    documents = _state.value.documents.filterNot { it.id == docId },
                    error = null
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = "No se pudo borrar el documento")
            }
        }
    }

    val filteredDocuments: List<DocumentModel>
        get() = _state.value.filterStatus?.let { filter ->
            _state.value.documents.filter { it.status == filter }
        } ?: _state.value.documents
}
