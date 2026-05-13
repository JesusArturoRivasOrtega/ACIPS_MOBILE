package com.example.acips.data.model

data class Tramite(
    val id: String = "",
    val userId: String = "",
    val programaId: String = "",
    val programaNombre: String = "",
    val estado: TramiteEstado = TramiteEstado.VALIDADO,
    val folio: String = "",
    val dependencia: String = "",
    val fechaCreacion: Long = System.currentTimeMillis(),
    val fechaActualizacion: Long = System.currentTimeMillis(),
    val documentosValidados: List<String> = emptyList(),
    val historialEstados: List<HistorialEstado> = emptyList()
)

enum class TramiteEstado(val label: String) {
    VALIDADO("Documentos validados"),
    PRESENTADO("Trámite presentado"),
    EN_REVISION("En revisión"),
    INFO_ADICIONAL("Información adicional requerida"),
    APROBADO("Aprobado"),
    RECHAZADO("Rechazado")
}

data class HistorialEstado(
    val estado: TramiteEstado,
    val fecha: Long,
    val nota: String = ""
)
