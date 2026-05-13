package com.example.acips.data.model

enum class DocumentType(
    val displayName: String,
    val key: String,
    val scanAspectRatio: Float,
    val captureHint: String
) {
    INE("INE / Credencial de elector", "ine", 1.58f, "Alinea la credencial completa"),
    CURP("CURP actualizada", "curp", 0.72f, "Captura la hoja completa"),
    ACTA_NACIMIENTO("Acta de nacimiento", "acta_certificada", 0.72f, "Incluye folio, sellos y QR"),
    COMPROBANTE_DOMICILIO("Comprobante de domicilio", "comprobante_domicilio", 0.72f, "Incluye direccion, fecha y emisor"),
    CONSTANCIA_FISCAL("Constancia situacion fiscal", "constancia_situacion_fiscal", 0.72f, "Captura el PDF o la hoja completa"),
    PASAPORTE("Pasaporte", "pasaporte", 1.42f, "Incluye foto y zona de datos"),
    LICENCIA_CONDUCIR("Licencia de conducir", "licencia_conducir", 1.58f, "Alinea la licencia completa"),
    COMPROBANTE_INSCRIPCION("Comprobante de inscripcion", "comprobante_inscripcion", 0.72f, "Incluye alumno, escuela y ciclo"),
    CERTIFICADO_DISCAPACIDAD("Certificado de discapacidad", "certificado_discapacidad", 0.72f, "Incluye institucion, diagnostico y fecha"),
    ESTADO_CUENTA("Estado de cuenta bancario", "estado_cuenta", 0.72f, "Incluye titular, banco y CLABE"),
    ESCRITURA("Escritura o constancia de posesion", "escritura_o_posesion", 0.72f, "Incluye propietario, predio y autoridad"),
    CONSTANCIA_TIERRA("Constancia de posesion de tierra", "constancia_posesion_tierra", 0.72f, "Incluye parcela, ejido y autoridad"),
    CONSTANCIA_INDIGENA("Constancia de comunidad indigena", "constancia_comunidad_indigena", 0.72f, "Incluye comunidad, autoridad y fecha")
}

enum class DocumentStatus { PENDING, VALID, WARNING, ERROR }

data class DocumentModel(
    val id: String,
    val type: DocumentType,
    val status: DocumentStatus = DocumentStatus.PENDING,
    val localPath: String? = null,
    val lastValidated: Long? = null,
    val expiryDate: String? = null,
    val notes: String? = null
)

data class ValidationResult(
    val validationId: String? = null,
    val isValid: Boolean,
    val documentType: DocumentType,
    val checks: List<ValidationCheck>,
    val correctedImagePath: String? = null,
    val extractedCurp: String? = null,
    val extractedName: String? = null,
    val mainError: String? = null,
    val suggestion: String? = null,
    val datosExtraidos: Map<String, Any> = emptyMap(),
    val missingFields: List<String> = emptyList(),
    val tipoDetectado: String? = null,
    val vigente: Boolean = true,
    val guardado: Boolean = false,
    val verificadoPorUsuario: Boolean = false
)

data class ValidationCheck(
    val label: String,
    val passed: Boolean,
    val message: String
)
