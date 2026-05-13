package com.example.acips.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.acips.data.local.UserPreferencesRepository
import com.example.acips.data.model.UserProfile
import com.example.acips.data.remote.AcipsRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val prefsRepo: UserPreferencesRepository,
    private val repository: AcipsRepository
) : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _profile = MutableStateFlow(UserProfile())
    val profile: StateFlow<UserProfile> = _profile.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _elderMode = MutableStateFlow(false)
    val elderMode: StateFlow<Boolean> = _elderMode.asStateFlow()

    init {
        // Observar cambios en DataStore reactivamente
        combine(
            prefsRepo.userName,
            prefsRepo.userEmail,
            prefsRepo.userRol
        ) { name, email, rol ->
            Triple(name, email, rol)
        }.onEach { (name, email, rol) ->
            val firebaseUser = auth.currentUser
            val resolvedName = name
                ?: firebaseUser?.displayName?.takeIf { it.isNotBlank() }
                ?: email?.substringBefore("@")?.replaceFirstChar { it.uppercase() }
                ?: "Usuario"
            val resolvedEmail = email ?: firebaseUser?.email ?: ""
            _profile.value = _profile.value.copy(
                nombre = resolvedName,
                email = resolvedEmail,
                uid = firebaseUser?.uid ?: ""
            )
        }.launchIn(viewModelScope)

        // Al iniciar, traer datos frescos del backend
        fetchFromBackend()
    }

    private fun fetchFromBackend() {
        val user = auth.currentUser ?: return
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.syncUser()
                val nombre = response.nombre?.takeIf { it.isNotBlank() }
                    ?: user.displayName?.takeIf { it.isNotBlank() }
                    ?: response.email?.substringBefore("@")?.replaceFirstChar { it.uppercase() }
                    ?: "Usuario"
                // Guardar en DataStore para que el flow se actualice automáticamente
                prefsRepo.saveUserSession(
                    uid = response.uid,
                    email = response.email,
                    name = nombre,
                    rol = response.rol
                )
            } catch (_: Exception) {
                // Usar datos de Firebase Auth si el backend falla
                val nombre = user.displayName?.takeIf { it.isNotBlank() }
                    ?: user.email?.substringBefore("@")?.replaceFirstChar { it.uppercase() }
                    ?: "Usuario"
                _profile.value = _profile.value.copy(
                    nombre = nombre,
                    email = user.email ?: "",
                    uid = user.uid
                )
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleElderMode() { _elderMode.value = !_elderMode.value }

    fun updateProfile(updated: UserProfile) {
        _profile.value = updated
    }
}
