package com.example.acips.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ChecklistRemotoDto(
    @SerializedName("requisito_id") val requisitoId: Int? = null,
    @SerializedName("nombre") val nombre: String? = null,
    @SerializedName("estado") val estado: String? = null,
    @SerializedName("observacion") val observacion: String? = null
)

data class TramiteVirtualDto(
    @SerializedName("expediente_id") val expedienteId: String,
    @SerializedName("usuario_uid") val usuarioUid: String,
    @SerializedName("programa_id") val programaId: Int,
    @SerializedName("programa_nombre") val programaNombre: String,
    @SerializedName("modalidad") val modalidad: String? = null,
    @SerializedName("estado") val estado: String,
    @SerializedName("checklist") val checklist: List<ChecklistRemotoDto> = emptyList(),
    @SerializedName("observaciones_usuario") val observacionesUsuario: String? = null,
    @SerializedName("observaciones_admin") val observacionesAdmin: String? = null,
    @SerializedName("constancia_url") val constanciaUrl: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class MisTramitesVirtualesResponse(
    @SerializedName("tramites_virtuales") val tramitesVirtuales: List<TramiteVirtualDto> = emptyList()
)
