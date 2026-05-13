package com.example.acips.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.acips.data.local.UserPreferencesRepository
import com.example.acips.data.remote.AcipsRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.userProfileChangeRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val uid: String, val email: String?, val displayName: String?) : AuthState()
    data class Error(val message: String) : AuthState()
    object LoggedOut : AuthState()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AcipsRepository,
    private val prefsRepo: UserPreferencesRepository
) : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    val isLoggedIn: Boolean get() = auth.currentUser != null
    val currentUser get() = auth.currentUser

    init {
        val user = auth.currentUser
        if (user != null) {
            _authState.value = AuthState.Success(
                uid = user.uid,
                email = user.email,
                displayName = user.displayName
            )
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
                val user = result.user ?: throw Exception("Usuario no encontrado.")
                // Forzar refresh del token para tener datos actualizados
                user.getIdToken(true).await()
                // Sincronizar con backend y guardar datos
                val backendUser = syncAndSave()
                _authState.value = AuthState.Success(
                    uid = user.uid,
                    email = user.email,
                    displayName = backendUser ?: user.displayName
                )
            } catch (exc: FirebaseAuthInvalidUserException) {
                _authState.value = AuthState.Error("No existe una cuenta con ese correo.")
            } catch (exc: FirebaseAuthInvalidCredentialsException) {
                _authState.value = AuthState.Error("Contraseña incorrecta. Verifica tus datos.")
            } catch (exc: Exception) {
                _authState.value = AuthState.Error(
                    exc.message?.takeIf { it.isNotBlank() } ?: "Error al iniciar sesión."
                )
            }
        }
    }

    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
                val user = result.user ?: throw Exception("No se pudo crear la cuenta.")

                // Guardar nombre en Firebase Auth
                val profileUpdates = userProfileChangeRequest { displayName = name.trim() }
                user.updateProfile(profileUpdates).await()

                // Forzar refresh del token para que incluya el nombre en el claim
                user.getIdToken(true).await()

                // Sincronizar con backend y guardar datos
                syncAndSave()

                _authState.value = AuthState.Success(
                    uid = user.uid,
                    email = user.email,
                    displayName = name.trim()
                )
            } catch (exc: FirebaseAuthWeakPasswordException) {
                _authState.value = AuthState.Error("La contraseña debe tener al menos 6 caracteres.")
            } catch (exc: FirebaseAuthUserCollisionException) {
                _authState.value = AuthState.Error("Ya existe una cuenta con ese correo.")
            } catch (exc: FirebaseAuthInvalidCredentialsException) {
                _authState.value = AuthState.Error("El formato del correo no es válido.")
            } catch (exc: Exception) {
                _authState.value = AuthState.Error(
                    exc.message?.takeIf { it.isNotBlank() } ?: "Error al crear la cuenta."
                )
            }
        }
    }

    fun sendPasswordReset(email: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                auth.sendPasswordResetEmail(email.trim()).await()
                onSuccess()
            } catch (exc: Exception) {
                onError(exc.message ?: "No se pudo enviar el correo de recuperación.")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            prefsRepo.clearUserSession()
            auth.signOut()
            _authState.value = AuthState.LoggedOut
        }
    }

    fun resetState() {
        val user = auth.currentUser
        _authState.value = if (user != null) {
            AuthState.Success(uid = user.uid, email = user.email, displayName = user.displayName)
        } else {
            AuthState.Idle
        }
    }

    /**
     * Llama al backend para sincronizar el usuario, guarda los datos en DataStore
     * y retorna el nombre registrado en el backend (puede diferir de Firebase Auth).
     */
    private suspend fun syncAndSave(): String? {
        return try {
            val response = repository.syncUser()
            val nombre = response.nombre?.takeIf { it.isNotBlank() }
                ?: auth.currentUser?.displayName?.takeIf { it.isNotBlank() }
            prefsRepo.saveUserSession(
                uid = response.uid,
                email = response.email,
                name = nombre,
                rol = response.rol
            )
            nombre
        } catch (_: Exception) {
            // Si el backend falla, guardamos lo que tenemos de Firebase
            val user = auth.currentUser
            if (user != null) {
                prefsRepo.saveUserSession(
                    uid = user.uid,
                    email = user.email,
                    name = user.displayName,
                    rol = null
                )
            }
            auth.currentUser?.displayName
        }
    }
}
