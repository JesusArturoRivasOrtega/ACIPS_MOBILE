package com.example.acips.data.remote.dto

import com.google.gson.annotations.SerializedName

data class SyncUserResponse(
    @SerializedName("uid") val uid: String,
    @SerializedName("email") val email: String?,
    @SerializedName("nombre") val nombre: String?,
    @SerializedName("rol") val rol: String?,
    @SerializedName("activo") val activo: Boolean?,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("last_login_at") val lastLoginAt: String?
)

data class DocumentoResumen(
    @SerializedName("validacion_id") val validacionId: String?,
    @SerializedName("sesion_id") val sesionId: String?,
    @SerializedName("tipo_documento") val tipoDocumento: String?,
    @SerializedName("tipo_esperado") val tipoEsperado: String?,
    @SerializedName("es_correcto") val esCorrecto: Boolean?,
    @SerializedName("legible") val legible: Boolean?,
    @SerializedName("vigente") val vigente: Boolean?,
    @SerializedName("datos_extraidos") val datosExtraidos: Map<String, Any>?,
    @SerializedName("observacion") val observacion: String?,
    @SerializedName("verificado_por_usuario") val verificadoPorUsuario: Boolean?,
    @SerializedName("created_at") val createdAt: String?
)

data class MisDocumentosResponse(
    @SerializedName("documentos") val documentos: List<DocumentoResumen>,
    @SerializedName("total") val total: Int
)
