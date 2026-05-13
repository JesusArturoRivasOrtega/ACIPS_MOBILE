package com.example.acips.data.model

import com.google.gson.annotations.SerializedName

data class Program(
    val id: String,
    val nombre: String,
    val institucion: String,
    val descripcion: String,
    val monto: Double?,
    val periodicidad: String,
    val categoria: String,
    @SerializedName("requisitos_elegibilidad")
    val requisitosElegibilidad: RequisitosElegibilidad,
    @SerializedName("documentos_requeridos")
    val documentosRequeridos: List<String>,
    @SerializedName("donde_tramitar")
    val dondeTramitar: String,
    @SerializedName("url_oficial")
    val urlOficial: String,
    @SerializedName("tiempo_respuesta_dias")
    val tiempoRespuestaDias: Int,
    val vigencia: String,
    val keywords: List<String>
)

data class RequisitosElegibilidad(
    @SerializedName("edad_minima")       val edadMinima: Int?,
    @SerializedName("edad_maxima")       val edadMaxima: Int?,
    @SerializedName("tiene_pension_formal") val tienePensionFormal: Boolean?,
    @SerializedName("ingreso_maximo_mensual") val ingresoMaximoMensual: Double?,
    @SerializedName("escolaridad_maxima") val escolaridadMaxima: String?,
    @SerializedName("tiene_hijos")       val tieneHijos: Boolean?,
    @SerializedName("discapacidad")      val discapacidad: Boolean?,
    @SerializedName("municipios_aplicables") val municipiosAplicables: String
)

data class EligibilityResult(
    val program: Program,
    val probability: Int,
    val checks: List<EligibilityCheck>,
    val isEligible: Boolean
)

data class EligibilityCheck(
    val label: String,
    val passed: Boolean,
    val critical: Boolean,
    val message: String
)
