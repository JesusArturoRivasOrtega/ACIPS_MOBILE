package com.example.acips.data.remote.dto

import com.example.acips.data.model.DocumentModel
import com.example.acips.data.model.DocumentStatus
import com.example.acips.data.model.DocumentType
import com.example.acips.data.model.HistorialEstado
import com.example.acips.data.model.Tramite
import com.example.acips.data.model.TramiteEstado
import java.text.SimpleDateFormat
import java.time.Instant
import java.util.Locale

fun DocumentoResumen.toDocumentModel(index: Int): DocumentModel? {
    val type = tipoDocumento?.let { key ->
        DocumentType.entries.firstOrNull { it.key == key }
            ?: DocumentType.entries.firstOrNull { it.key == tipoEsperado }
    } ?: tipoEsperado?.let { key ->
        DocumentType.entries.firstOrNull { it.key == key }
    } ?: return null

    val status = when {
        esCorrecto == true && legible == true && vigente != false -> DocumentStatus.VALID
        esCorrecto == false || legible == false -> DocumentStatus.ERROR
        vigente == false -> DocumentStatus.WARNING
        else -> DocumentStatus.PENDING
    }

    return DocumentModel(
        id = validacionId ?: sesionId ?: "doc_$index",
        type = type,
        status = status,
        lastValidated = createdAt.parseApiDate(),
        notes = observacion?.takeIf { it.isNotBlank() }
            ?: if (verificadoPorUsuario == true) "Verificado por ti" else null
    )
}

fun TramiteVirtualDto.toTramite(index: Int): Tramite {
    val createdAtMs = createdAt.parseApiDate() ?: System.currentTimeMillis()
    val updatedAtMs = updatedAt.parseApiDate() ?: createdAtMs
    val mappedState = estado.toTramiteEstado()
    val latestNote = observacionesAdmin?.takeIf { it.isNotBlank() }
        ?: observacionesUsuario?.takeIf { it.isNotBlank() }

    val historial = buildList {
        add(HistorialEstado(TramiteEstado.VALIDADO, createdAtMs, "Documentos listos para envio."))
        add(HistorialEstado(TramiteEstado.PRESENTADO, createdAtMs, "Expediente enviado correctamente."))
        if (mappedState != TramiteEstado.PRESENTADO || updatedAtMs != createdAtMs) {
            add(HistorialEstado(mappedState, updatedAtMs, latestNote ?: mappedState.defaultNote()))
        }
    }

    return Tramite(
        id = expedienteId.ifBlank { "tramite_$index" },
        userId = usuarioUid,
        programaId = programaId.toString(),
        programaNombre = programaNombre,
        estado = mappedState,
        folio = expedienteId,
        dependencia = modalidad?.replaceFirstChar { it.uppercase() } ?: "Tramite virtual",
        fechaCreacion = createdAtMs,
        fechaActualizacion = updatedAtMs,
        documentosValidados = checklist
            .filter { it.estado.equals("aprobado", ignoreCase = true) }
            .mapNotNull { it.nombre?.takeIf(String::isNotBlank) },
        historialEstados = historial
    )
}

private fun String?.parseApiDate(): Long? {
    if (this.isNullOrBlank()) return null

    return runCatching { Instant.parse(this).toEpochMilli() }.getOrNull()
        ?: runCatching {
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).parse(this)?.time
        }.getOrNull()
}

private fun String.toTramiteEstado(): TramiteEstado = when (lowercase(Locale.getDefault())) {
    "enviado" -> TramiteEstado.PRESENTADO
    "aprobado", "constancia_emitida" -> TramiteEstado.APROBADO
    "rechazado" -> TramiteEstado.RECHAZADO
    else -> TramiteEstado.EN_REVISION
}

private fun TramiteEstado.defaultNote(): String = when (this) {
    TramiteEstado.VALIDADO -> "Documentos validados."
    TramiteEstado.PRESENTADO -> "Expediente presentado."
    TramiteEstado.EN_REVISION -> "Expediente en revision administrativa."
    TramiteEstado.INFO_ADICIONAL -> "Se requiere informacion adicional."
    TramiteEstado.APROBADO -> "Tramite aprobado."
    TramiteEstado.RECHAZADO -> "Tramite rechazado."
}
