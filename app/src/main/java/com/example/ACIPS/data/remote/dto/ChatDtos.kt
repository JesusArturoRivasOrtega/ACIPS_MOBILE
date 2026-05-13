package com.example.acips.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PerfilUsuarioDto(
    @SerializedName("edad") val edad: Int?,
    @SerializedName("municipio") val municipio: String?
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
