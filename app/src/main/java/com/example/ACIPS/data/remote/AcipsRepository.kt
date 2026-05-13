package com.example.acips.data.remote

import android.content.Context
import android.net.Uri
import android.util.Base64
import com.example.acips.core.util.ImageOptimizer
import com.example.acips.data.model.DocumentType
import com.example.acips.data.model.UserProfile
import com.example.acips.data.model.ValidationCheck
import com.example.acips.data.model.ValidationResult
import com.example.acips.data.remote.dto.ChatRequest
import com.example.acips.data.remote.dto.DocumentoResumen
import com.example.acips.data.remote.dto.MisDocumentosResponse
import com.example.acips.data.remote.dto.MisTramitesVirtualesResponse
import com.example.acips.data.remote.dto.PerfilUsuarioDto
import com.example.acips.data.remote.dto.SyncUserResponse
import com.example.acips.data.remote.dto.ValidarDocumentoRequest
import com.example.acips.data.remote.dto.ValidarDocumentoResponse
import com.example.acips.service.OcrService
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.HttpException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AcipsRepository @Inject constructor(
    private val api: AcipsApiService,
    private val imageOptimizer: ImageOptimizer,
    private val ocrService: OcrService
) {

    suspend fun sendChatMessage(
        mensaje: String,
        sesionId: String,
        profile: UserProfile?
    ): String = withContext(Dispatchers.IO) {
        val perfil = PerfilUsuarioDto(
            edad = profile?.edad?.takeIf { it > 0 },
            municipio = profile?.municipio?.takeIf { it.isNotBlank() }
        )
        try {
            val response = api.chat(
                ChatRequest(
                    sesionId = sesionId,
                    mensaje = mensaje,
                    perfilUsuario = perfil
                )
            )
            response.respuesta
        } catch (exc: HttpException) {
            throw IllegalStateException(extractApiErrorMessage(exc), exc)
        }
    }

    suspend fun validarDocumento(
        uri: Uri,
        documentType: DocumentType,
        context: Context
    ): ValidationResult = withContext(Dispatchers.IO) {
        val (base64, mimeType) = uriToBase64(uri, context)
        val clientText = ocrService.extractText(uri, context).takeIf { it.length >= 20 }
        val uid = getCurrentUserUid()
        try {
            val response = api.validarDocumento(
                ValidarDocumentoRequest(
                    sesionId = UUID.randomUUID().toString(),
                    requisitoId = documentType.ordinal,
                    tipoEsperado = documentType.key,
                    archivoBase64 = base64,
                    mimeType = mimeType,
                    usuarioUid = uid,
                    textoExtraido = clientText
                )
            )
            mapToValidationResult(response, documentType)
        } catch (exc: HttpException) {
            throw IllegalStateException(extractApiErrorMessage(exc), exc)
        }
    }

    suspend fun syncUser(): SyncUserResponse = withContext(Dispatchers.IO) {
        api.syncUser()
    }

    suspend fun misDocumentos(): MisDocumentosResponse = withContext(Dispatchers.IO) {
        api.misDocumentos()
    }

    suspend fun misTramitesVirtuales(): MisTramitesVirtualesResponse = withContext(Dispatchers.IO) {
        api.misTramitesVirtuales()
    }

    private fun mapToValidationResult(
        dto: ValidarDocumentoResponse,
        documentType: DocumentType
    ): ValidationResult {
        val checks = buildList {
            add(ValidationCheck("Legibilidad", dto.legible, if (dto.legible) "Documento legible" else "Documento difícil de leer"))
            add(ValidationCheck("Vigencia", dto.vigente, if (dto.vigente) "Documento vigente" else "Documento posiblemente vencido"))
            add(ValidationCheck("Tipo correcto", dto.esCorrecto, if (dto.esCorrecto) "Tipo de documento correcto" else "El tipo no coincide con lo esperado"))
            dto.camposFaltantes.forEach { campo ->
                add(ValidationCheck("Campo: $campo", false, "Falta el campo: $campo"))
            }
        }
        val mainError = dto.erroresDetectados.firstOrNull() ?: dto.observacion.takeIf { it.isNotBlank() }

        val datos = dto.datosExtraidos ?: emptyMap()
        return ValidationResult(
            isValid = dto.esCorrecto && dto.legible && dto.vigente,
            documentType = documentType,
            checks = checks,
            mainError = mainError,
            suggestion = dto.mensajeCorreccion.takeIf { it.isNotBlank() },
            extractedCurp = datos["curp"]?.toString(),
            extractedName = (datos["nombre_completo"] ?: datos["nombre_titular"] ?: datos["nombre_fiscal"])?.toString(),
            datosExtraidos = datos,
            tipoDetectado = dto.tipoDetectado,
            vigente = dto.vigente
        )
    }

    private fun uriToBase64(uri: Uri, context: Context): Pair<String, String> {
        val optimizedImage = imageOptimizer.optimizeForUpload(context, uri)
        val base64 = Base64.encodeToString(optimizedImage.bytes, Base64.NO_WRAP)
        return Pair(base64, optimizedImage.mimeType)
    }

    private fun extractApiErrorMessage(exc: HttpException): String {
        val rawBody = exc.response()?.errorBody()?.string().orEmpty()
        if (rawBody.isBlank()) {
            return "El servidor no pudo validar el documento."
        }
        return runCatching {
            JSONObject(rawBody).optString("error")
        }.getOrNull().takeIf { !it.isNullOrBlank() }
            ?: "El servidor no pudo validar el documento."
    }

    private suspend fun getCurrentUserUid(): String? = try {
        FirebaseAuth.getInstance().currentUser?.getIdToken(false)?.await()
        FirebaseAuth.getInstance().currentUser?.uid
    } catch (_: Exception) {
        null
    }
}
