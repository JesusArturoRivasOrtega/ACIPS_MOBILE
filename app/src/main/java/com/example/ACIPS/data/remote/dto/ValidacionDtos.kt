package com.example.acips.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ValidarDocumentoRequest(
    @SerializedName("sesion_id") val sesionId: String,
    @SerializedName("requisito_id") val requisitoId: Int,
    @SerializedName("tipo_esperado") val tipoEsperado: String,
    @SerializedName("archivo_base64") val archivoBase64: String,
    @SerializedName("mime_type") val mimeType: String?,
    @SerializedName("usuario_uid") val usuarioUid: String? = null,
    @SerializedName("texto_extraido") val textoExtraido: String? = null,
    @SerializedName("guardar") val guardar: Boolean = true,
    @SerializedName("datos_corregidos") val datosCorregidos: Map<String, Any>? = null,
    @SerializedName("verificado_por_usuario") val verificadoPorUsuario: Boolean = false
)

data class ValidarDocumentoResponse(
    @SerializedName("validacion_id") val validacionId: String?,
    @SerializedName("es_correcto") val esCorrecto: Boolean,
    @SerializedName("legible") val legible: Boolean,
    @SerializedName("vigente") val vigente: Boolean,
    @SerializedName("requiere_revision") val requiereRevision: Boolean,
    @SerializedName("guardado") val guardado: Boolean,
    @SerializedName("verificado_por_usuario") val verificadoPorUsuario: Boolean,
    @SerializedName("tipo_detectado") val tipoDetectado: String,
    @SerializedName("medio_extraccion") val medioExtraccion: String,
    @SerializedName("observacion") val observacion: String,
    @SerializedName("errores_detectados") val erroresDetectados: List<String>,
    @SerializedName("campos_esperados") val camposEsperados: List<String>,
    @SerializedName("campos_faltantes") val camposFaltantes: List<String>,
    @SerializedName("mensaje_correccion") val mensajeCorreccion: String,
    @SerializedName("datos_extraidos") val datosExtraidos: Map<String, Any>?,
    @SerializedName("ocr_confidence_avg") val ocrConfidenceAvg: Float?
)
