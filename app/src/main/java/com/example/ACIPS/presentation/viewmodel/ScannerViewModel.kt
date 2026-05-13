package com.example.acips.presentation.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.acips.data.model.DocumentType
import com.example.acips.data.model.ValidationResult
import com.example.acips.data.remote.AcipsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class ScannerPhase { IDLE, CORRECTING, EXTRACTING, VALIDATING, DONE, ERROR }

data class ImageQuality(
    val brightness: Int = 128,      // 0–255, avg Y-plane value
    val blurVariance: Double = 1000.0, // high = sharp, low = blurry
    val isTooDark: Boolean = false,
    val isBlurry: Boolean = false,
    val isTooClose: Boolean = false
) {
    val isOk: Boolean get() = !isTooDark && !isBlurry && !isTooClose
    val encuadreOk: Boolean get() = !isTooClose
    val iluminacionOk: Boolean get() = !isTooDark
    val enfoqueOk: Boolean get() = !isBlurry
}

data class ScannerState(
    val phase: ScannerPhase = ScannerPhase.IDLE,
    val progress: Float = 0f,
    val documentType: DocumentType = DocumentType.INE,
    val capturedUri: Uri? = null,
    val result: ValidationResult? = null,
    val error: String? = null,
    val quality: ImageQuality = ImageQuality()
)

@HiltViewModel
class ScannerViewModel @Inject constructor(
    private val repository: AcipsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ScannerState())
    val state: StateFlow<ScannerState> = _state.asStateFlow()

    private var isProcessing = false

    fun setDocumentType(type: DocumentType) {
        _state.value = _state.value.copy(documentType = type)
    }

    fun updateQuality(brightness: Int, blurVariance: Double) {
        if (_state.value.phase != ScannerPhase.IDLE) return
        _state.value = _state.value.copy(
            quality = ImageQuality(
                brightness = brightness,
                blurVariance = blurVariance,
                isTooDark = brightness < 60,
                isBlurry = blurVariance < 250.0,
                isTooClose = false
            )
        )
    }

    fun processImage(uri: Uri, context: Context) {
        if (isProcessing) return

        viewModelScope.launch {
            isProcessing = true
            _state.value = _state.value.copy(
                capturedUri = uri,
                phase = ScannerPhase.CORRECTING,
                progress = 0.15f,
                result = null,
                error = null
            )

            try {
                _state.value = _state.value.copy(phase = ScannerPhase.EXTRACTING, progress = 0.45f)

                val result = repository.validarDocumento(
                    uri = uri,
                    documentType = _state.value.documentType,
                    context = context
                )

                _state.value = _state.value.copy(phase = ScannerPhase.VALIDATING, progress = 0.85f)
                _state.value = _state.value.copy(phase = ScannerPhase.DONE, progress = 1f, result = result)

            } catch (exc: Exception) {
                val msg = exc.message?.takeIf { it.isNotBlank() } ?: ""
                _state.value = _state.value.copy(
                    phase = ScannerPhase.ERROR,
                    error = mapErrorMessage(msg)
                )
            } finally {
                isProcessing = false
            }
        }
    }

    suspend fun confirmVerifiedDocument(
        context: Context,
        correctedData: Map<String, Any>
    ): ValidationResult {
        val uri = _state.value.capturedUri
            ?: throw IllegalStateException("No hay una imagen pendiente por guardar.")

        _state.value = _state.value.copy(
            phase = ScannerPhase.VALIDATING,
            progress = 0.9f,
            error = null
        )

        return try {
            val savedResult = repository.confirmarDocumento(
                uri = uri,
                documentType = _state.value.documentType,
                context = context,
                datosCorregidos = correctedData
            )
            _state.value = _state.value.copy(
                phase = ScannerPhase.DONE,
                progress = 1f,
                result = savedResult
            )
            savedResult
        } catch (exc: Exception) {
            val msg = exc.message?.takeIf { it.isNotBlank() } ?: ""
            _state.value = _state.value.copy(
                phase = ScannerPhase.ERROR,
                error = mapErrorMessage(msg)
            )
            throw exc
        }
    }

    fun reset() {
        _state.value = ScannerState()
        isProcessing = false
    }

    private fun mapErrorMessage(raw: String): String = when {
        raw.contains("tiempo", ignoreCase = true) || raw.contains("timeout", ignoreCase = true) ->
            "El procesamiento tardó demasiado. Asegúrate de tener buena iluminación y vuelve a intentarlo."
        raw.contains("legib", ignoreCase = true) || raw.contains("leer", ignoreCase = true) ->
            "No se pudo leer el documento. Verifica que esté bien iluminado, enfocado y sin reflejos."
        raw.contains("identificar", ignoreCase = true) || raw.contains("identific", ignoreCase = true) ->
            "No se reconoció el documento. Asegúrate de enfocar un documento oficial válido."
        raw.contains("base64", ignoreCase = true) || raw.contains("inválido", ignoreCase = true) ->
            "Error al procesar la imagen. Intenta tomar la foto de nuevo."
        raw.contains("conexion", ignoreCase = true) || raw.contains("connect", ignoreCase = true) ->
            "Sin conexión. Verifica tu internet e intenta de nuevo."
        raw.isNotBlank() -> raw
        else -> "Error al procesar el documento. Intenta con buena iluminación y foco."
    }
}
