package com.example.acips.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PerfilUsuarioDto(
    @SerializedName("edad") val edad: Int?,
    @SerializedName("municipio") val municipio: String?,
    @SerializedName("sexo") val sexo: String? = null,
    @SerializedName("vive_zona_rural") val viveZonaRural: Boolean? = null,
    @SerializedName("tiene_seguridad_social") val tieneSeguridadSocial: Boolean? = null,
    @SerializedName("nivel_ingreso_mensual") val nivelIngresoMensual: String? = null,
    @SerializedName("tiene_discapacidad") val tieneDiscapacidad: Boolean? = null,
    @SerializedName("estudia") val estudia: Boolean? = null,
    @SerializedName("situacion_laboral") val situacionLaboral: String? = null,
    @SerializedName("numero_hijos") val numeroHijos: Int? = null,
    @SerializedName("vivienda_precaria") val viviendaPrecaria: Boolean? = null
)

data class ChatRequest(
    @SerializedName("sesion_id") val sesionId: String,
    @SerializedName("mensaje") val mensaje: String,
    @SerializedName("perfil_usuario") val perfilUsuario: PerfilUsuarioDto
)

data class ChatResponse(
    @SerializedName("respuesta") val respuesta: String,
    @SerializedName("programas_relacionados") val programasRelacionados: List<String>
)
