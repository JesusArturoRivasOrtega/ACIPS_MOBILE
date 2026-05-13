package com.example.acips.service

import android.content.Context
import android.net.Uri
import com.example.acips.data.model.DocumentType
import com.example.acips.data.model.ValidationCheck
import com.example.acips.data.model.ValidationResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DocumentValidatorService @Inject constructor(
    private val ocr: OcrService
) {
    suspend fun validate(uri: Uri, type: DocumentType, context: Context): ValidationResult {
        val text = ocr.extractText(uri, context)
        return when (type) {
            DocumentType.INE                   -> validateINE(text)
            DocumentType.CURP                  -> validateCURPDoc(text)
            DocumentType.ACTA_NACIMIENTO       -> validateActaNacimiento(text)
            DocumentType.COMPROBANTE_DOMICILIO -> validateComprobanteDomicilio(text)
            DocumentType.CERTIFICADO_DISCAPACIDAD -> validateCertDiscapacidad(text)
            else                               -> validateGeneric(text, type)
        }
    }

    private fun validateINE(text: String): ValidationResult {
        val checks = mutableListOf<ValidationCheck>()

        val hasInstitution = text.uppercase().contains("INSTITUTO NACIONAL ELECTORAL") ||
                text.uppercase().contains("CREDENCIAL PARA VOTAR")
        checks += ValidationCheck("Institución emisora", hasInstitution,
            if (hasInstitution) "INE detectada" else "No se detecta el encabezado del INE")

        val curp = ocr.extractCurp(text)
        checks += ValidationCheck("CURP presente", curp?.length == 18,
            if (curp != null) "CURP: $curp" else "No se pudo leer la CURP")

        val yearMatch = Regex("\\b20(2[5-9]|3\\d)\\b").find(text)
        val hasVigencia = yearMatch != null
        checks += ValidationCheck("Vigencia", hasVigencia,
            if (hasVigencia) "Vigente hasta ${yearMatch?.value}" else "No se detecta la fecha de vigencia")

        val name = ocr.extractName(text)
        val hasName = name != null && name.split(" ").size >= 2
        checks += ValidationCheck("Nombre legible", hasName,
            if (hasName) "Nombre: $name" else "El nombre no es legible. Mejora la iluminación.")

        val allPassed = checks.all { it.passed }
        val failed = checks.filter { !it.passed }
        return ValidationResult(
            isValid = allPassed,
            documentType = DocumentType.INE,
            checks = checks,
            extractedCurp = curp,
            extractedName = name,
            mainError = failed.firstOrNull()?.message,
            suggestion = if (failed.any { it.label == "Vigencia" })
                "Asegúrate de que la parte inferior del INE sea visible en la foto."
            else if (failed.any { it.label == "Nombre legible" })
                "Fotografía el INE con buena iluminación, sin sombras."
            else null
        )
    }

    private fun validateCURPDoc(text: String): ValidationResult {
        val checks = mutableListOf<ValidationCheck>()
        val curp = ocr.extractCurp(text)
        checks += ValidationCheck("CURP extraída", curp?.length == 18,
            curp ?: "La CURP no es legible. Imprime una nueva en gob.mx/curp")
        val hasRenapo = text.uppercase().run { contains("RENAPO") || contains("REGISTRO NACIONAL") }
        checks += ValidationCheck("Documento oficial RENAPO", hasRenapo,
            if (hasRenapo) "Documento oficial verificado" else "No parece ser una CURP oficial")
        val name = ocr.extractName(text)
        checks += ValidationCheck("Nombre completo", name != null, name ?: "El nombre no es legible")
        val date = ocr.extractBirthDate(text)
        checks += ValidationCheck("Fecha de nacimiento", date != null,
            date ?: "Fecha de nacimiento no legible. Asegúrate de que toda la hoja sea visible.")
        return ValidationResult(
            isValid = checks.all { it.passed }, documentType = DocumentType.CURP,
            checks = checks, extractedCurp = curp, extractedName = name,
            mainError = checks.firstOrNull { !it.passed }?.message
        )
    }

    private fun validateActaNacimiento(text: String): ValidationResult {
        val checks = mutableListOf<ValidationCheck>()
        val hasRC = text.uppercase().run {
            contains("REGISTRO CIVIL") || contains("ACTA DE NACIMIENTO") || contains("OFICIALÍA")
        }
        checks += ValidationCheck("Encabezado oficial", hasRC,
            if (hasRC) "Acta del Registro Civil detectada" else "No se detecta el sello del Registro Civil")
        val name = ocr.extractName(text)
        checks += ValidationCheck("Nombre del registrado", name != null, name ?: "Nombre no legible")
        val date = ocr.extractBirthDate(text)
        checks += ValidationCheck("Fecha de nacimiento", date != null, date ?: "Fecha no detectada")
        val hasFolio = Regex("FOLIO[:\\s#]+[\\d\\/]+", RegexOption.IGNORE_CASE).containsMatchIn(text)
        checks += ValidationCheck("Número de folio", hasFolio,
            if (hasFolio) "Folio detectado" else "El folio no es visible. Incluye la página completa.")
        return ValidationResult(
            isValid = checks.all { it.passed }, documentType = DocumentType.ACTA_NACIMIENTO,
            checks = checks, extractedName = name,
            mainError = checks.firstOrNull { !it.passed }?.message
        )
    }

    private fun validateComprobanteDomicilio(text: String): ValidationResult {
        val checks = mutableListOf<ValidationCheck>()
        val hasDate = Regex(
            """\b(0?[1-9]|[12]\d|3[01])[\/\-\s](ene|feb|mar|abr|may|jun|jul|ago|sep|oct|nov|dic|\d{1,2})[\/\-\s](20\d{2})\b""",
            RegexOption.IGNORE_CASE
        ).containsMatchIn(text)
        checks += ValidationCheck("Fecha reciente", hasDate,
            if (hasDate) "Fecha detectada" else "No se detecta la fecha. Debe ser de los últimos 3 meses.")
        val hasAddress = Regex(
            "\\b(CALLE|AV\\.|AVENIDA|BLVD\\.|BOULEVARD|COL\\.|COLONIA)\\b", RegexOption.IGNORE_CASE
        ).containsMatchIn(text)
        checks += ValidationCheck("Dirección visible", hasAddress,
            if (hasAddress) "Dirección detectada" else "La dirección no es legible. Incluye toda la hoja.")
        val issuers = listOf("CFE","COMISIÓN FEDERAL","TELMEX","IZZI","MEGACABLE","TOTALPLAY","PREDIAL","AGUA","SAPAM","SIMAS","CAABSA")
        val hasIssuer = issuers.any { text.uppercase().contains(it) }
        checks += ValidationCheck("Institución emisora", hasIssuer,
            if (hasIssuer) "Emisor verificado" else "Usa un recibo de luz, agua, teléfono o predial.")
        return ValidationResult(
            isValid = checks.all { it.passed }, documentType = DocumentType.COMPROBANTE_DOMICILIO,
            checks = checks, mainError = checks.firstOrNull { !it.passed }?.message
        )
    }

    private fun validateCertDiscapacidad(text: String): ValidationResult {
        val checks = mutableListOf<ValidationCheck>()
        val hasInst = text.uppercase().run { contains("IMSS") || contains("ISSSTE") || contains("DISCAPACIDAD") }
        checks += ValidationCheck("Institución médica oficial", hasInst,
            if (hasInst) "Institución verificada" else "No se detecta el sello de una institución médica oficial.")
        val name = ocr.extractName(text)
        checks += ValidationCheck("Nombre del paciente", name != null, name ?: "Nombre no legible")
        return ValidationResult(
            isValid = checks.all { it.passed }, documentType = DocumentType.CERTIFICADO_DISCAPACIDAD,
            checks = checks, extractedName = name,
            mainError = checks.firstOrNull { !it.passed }?.message
        )
    }

    private fun validateGeneric(text: String, type: DocumentType): ValidationResult {
        val isLegible = text.trim().length > 20
        return ValidationResult(
            isValid = isLegible, documentType = type,
            checks = listOf(ValidationCheck("Legibilidad", isLegible,
                if (isLegible) "Documento legible" else "El documento no es legible. Mejora la iluminación.")),
            mainError = if (!isLegible) "Documento ilegible" else null
        )
    }
}
