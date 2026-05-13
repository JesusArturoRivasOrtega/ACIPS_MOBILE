package com.example.acips.data.model

data class UserProfile(
    val uid: String = "",
    val email: String = "",
    val nombre: String = "",
    val edad: Int = 0,
    val municipio: String = "",
    val estado: String = "",
    val numeroHijos: Int = 0,
    val tieneDiscapacidad: Boolean = false,
    val tienePensionFormal: Boolean = false,
    val ingresoMensualAprox: Double? = null,
    val estudia: Boolean = false,
    val situacionLaboral: String = "",
    val elderMode: Boolean = false,
    val perfilCompleto: Int = 0
)
