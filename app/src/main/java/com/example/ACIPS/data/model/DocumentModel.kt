package com.example.acips.data.model

enum class DocumentType(val displayName: String, val key: String) {
    INE("INE / Credencial de elector", "ine"),
    CURP("CURP actualizada", "curp"),
    ACTA_NACIMIENTO("Acta de nacimiento", "acta_certificada"),
    COMPROBANTE_DOMICILIO("Comprobante de domicilio", "comprobante_domicilio"),
    CONSTANCIA_FISCAL("Constancia situación fiscal", "constancia_situacion_fiscal"),
    PASAPORTE("Pasaporte", "pasaporte"),
    LICENCIA_CONDUCIR("Licencia de conducir", "licencia_conducir"),
    COMPROBANTE_INSCRIPCION("Comprobante de inscripción", "comprobante_inscripcion"),
    CERTIFICADO_DISCAPACIDAD("Certificado de discapacidad", "certificado_discapacidad"),
    ESTADO_CUENTA("Estado de cuenta bancario", "estado_cuenta"),
    ESCRITURA("Escritura o constancia de posesión", "escritura_o_posesion"),
    CONSTANCIA_TIERRA("Constancia de posesión de tierra", "constancia_posesion_tierra"),
    CONSTANCIA_INDIGENA("Constancia de comunidad indígena", "constancia_comunidad_indigena")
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
    val isValid: Boolean,
    val documentType: DocumentType,
    val checks: List<ValidationCheck>,
    val correctedImagePath: String? = null,
    val extractedCurp: String? = null,
    val extractedName: String? = null,
    val mainError: String? = null,
    val suggestion: String? = null,
    val datosExtraidos: Map<String, Any> = emptyMap(),
    val tipoDetectado: String? = null,
    val vigente: Boolean = true
)

data class ValidationCheck(
    val label: String,
    val passed: Boolean,
    val message: String
)
