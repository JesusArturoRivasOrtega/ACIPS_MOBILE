package com.example.acips.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.acips.data.local.UserPreferencesRepository
import com.example.acips.data.model.DocumentModel
import com.example.acips.data.model.Tramite
import com.example.acips.data.remote.AcipsRepository
import com.example.acips.data.remote.dto.toDocumentModel
import com.example.acips.data.remote.dto.toTramite
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import javax.inject.Inject

data class HomeUiState(
    val documents: List<DocumentModel> = emptyList(),
    val tramites: List<Tramite> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    prefsRepo: UserPreferencesRepository,
    private val repository: AcipsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState(isLoading = true))
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        loadHomeData()
    }

    val displayName: StateFlow<String> = prefsRepo.userName
        .map { savedName ->
            savedName
                ?: FirebaseAuth.getInstance().currentUser?.displayName?.takeIf { it.isNotBlank() }
                ?: FirebaseAuth.getInstance().currentUser?.email
                    ?.substringBefore("@")
                    ?.replaceFirstChar { it.uppercase() }
                ?: "Usuario"
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FirebaseAuth.getInstance().currentUser?.displayName
                ?.takeIf { it.isNotBlank() }
                ?: FirebaseAuth.getInstance().currentUser?.email
                    ?.substringBefore("@")
                    ?.replaceFirstChar { it.uppercase() }
                ?: "Usuario"
        )

    val avatarInitial: StateFlow<String> = displayName
        .map { name ->
            name.split(" ")
                .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                .take(2)
                .joinToString("")
                .ifBlank { "?" }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = "?"
        )

    fun loadHomeData() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            _state.value = HomeUiState()
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            val (documents, tramites) = supervisorScope {
                val documentsResult = runCatching {
                    repository.misDocumentos().documentos.mapIndexedNotNull { index, dto ->
                        dto.toDocumentModel(index)
                    }
                }
                val tramitesResult = runCatching {
                    repository.misTramitesVirtuales().tramitesVirtuales
                        .mapIndexed { index, dto -> dto.toTramite(index) }
                        .sortedByDescending { it.fechaActualizacion }
                }

                Pair(
                    documentsResult.getOrDefault(emptyList()),
                    tramitesResult.getOrDefault(emptyList())
                )
            }

            _state.value = HomeUiState(
                documents = documents,
                tramites = tramites,
                isLoading = false,
                error = null
            )
        }
    }
}
