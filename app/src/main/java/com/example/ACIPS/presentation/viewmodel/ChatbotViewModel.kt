package com.example.acips.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.acips.data.model.ChatMessage
import com.example.acips.data.model.UserProfile
import com.example.acips.data.remote.AcipsRepository
import retrofit2.HttpException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class ChatbotUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false,
    val isListening: Boolean = false
)

@HiltViewModel
class ChatbotViewModel @Inject constructor(
    private val repository: AcipsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ChatbotUiState())
    val state: StateFlow<ChatbotUiState> = _state.asStateFlow()

    private var userProfile: UserProfile? = null
    private val sesionId: String = UUID.randomUUID().toString()

    init { addWelcomeMessage() }

    fun setProfile(profile: UserProfile) { userProfile = profile }

    private fun addWelcomeMessage() {
        val welcome = ChatMessage(
            id = "welcome",
            text = "Hola, soy tu asistente ACIPS.\n\nPuedo ayudarte con:\n- Saber a que apoyos tienes derecho\n- Entender por que se observo un documento\n- Encontrar la oficina mas cercana\n- Guiarte paso a paso en tu tramite\n\n¿En que te puedo ayudar hoy?",
            isUser = false
        )
        _state.value = _state.value.copy(messages = listOf(welcome))
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        val userMsg = ChatMessage(id = UUID.randomUUID().toString(), text = text, isUser = true)
        _state.value = _state.value.copy(
            messages = _state.value.messages + userMsg,
            isLoading = true
        )
        viewModelScope.launch {
            try {
                val response = repository.sendChatMessage(
                    mensaje = text,
                    sesionId = sesionId,
                    profile = userProfile
                )
                val botMsg = ChatMessage(id = UUID.randomUUID().toString(), text = response, isUser = false)
                _state.value = _state.value.copy(
                    messages = _state.value.messages + botMsg,
                    isLoading = false
                )
            } catch (e: Exception) {
                val errorText = when {
                    e is HttpException && e.code() == 401 -> "Necesitas iniciar sesion para usar el asistente."
                    e is HttpException && e.code() >= 500 -> "El servidor tuvo un problema. Intenta de nuevo en un momento."
                    e is java.net.ConnectException || e is java.net.SocketTimeoutException ->
                        "No se pudo conectar al servidor. Verifica que estes en la misma red Wi-Fi."
                    e.message?.isNotBlank() == true -> e.message ?: "Ocurrio un error inesperado. Intenta de nuevo."
                    else -> "Ocurrio un error inesperado. Intenta de nuevo."
                }
                val errMsg = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    text = errorText,
                    isUser = false,
                    isError = true
                )
                _state.value = _state.value.copy(
                    messages = _state.value.messages + errMsg,
                    isLoading = false
                )
            }
        }
    }

    fun setListening(listening: Boolean) {
        _state.value = _state.value.copy(isListening = listening)
    }

    fun clearChat() {
        _state.value = ChatbotUiState()
        addWelcomeMessage()
    }
}
