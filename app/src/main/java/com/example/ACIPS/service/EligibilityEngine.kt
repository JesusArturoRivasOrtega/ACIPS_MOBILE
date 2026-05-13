package com.example.acips.service

import android.content.Context
import com.example.acips.data.model.EligibilityCheck
import com.example.acips.data.model.EligibilityResult
import com.example.acips.data.model.Program
import com.example.acips.data.model.UserProfile
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EligibilityEngine @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var programs: List<Program> = emptyList()

    fun initialize() {
        val json = context.assets.open("data/programs.json")
            .bufferedReader().use { it.readText() }
        val type = object : TypeToken<List<Program>>() {}.type
        programs = Gson().fromJson(json, type)
    }

    fun getEligiblePrograms(profile: UserProfile): List<EligibilityResult> {
        if (programs.isEmpty()) initialize()
        return programs
            .map { evaluateProgram(it, profile) }
            .filter { it.probability > 0 }
            .sortedByDescending { it.probability }
    }

    fun getProgramById(programId: String): Program? {
        if (programs.isEmpty()) initialize()
        return programs.firstOrNull { it.id == programId }
    }

    private fun evaluateProgram(program: Program, profile: UserProfile): EligibilityResult {
        val req = program.requisitosElegibilidad
        val checks = mutableListOf<EligibilityCheck>()
        var passedWeight = 0
        var totalWeight = 0

        req.edadMinima?.let { min ->
            totalWeight += 30
            val passed = profile.edad >= min
            if (passed) passedWeight += 30
            checks += EligibilityCheck(
                label = "Edad mínima: $min años",
                passed = passed,
                critical = true,
                message = if (passed) "Cumples la edad mínima" else "Necesitas al menos $min años"
            )
        }

        req.edadMaxima?.let { max ->
            totalWeight += 20
            val passed = profile.edad <= max
            if (passed) passedWeight += 20
            checks += EligibilityCheck(
                label = "Edad máxima: $max años",
                passed = passed,
                critical = true,
                message = if (passed) "Dentro del rango de edad" else "La edad máxima es $max años"
            )
        }

        if (req.tieneHijos == true) {
            totalWeight += 25
            val passed = profile.numeroHijos > 0
            if (passed) passedWeight += 25
            checks += EligibilityCheck(
                label = "Tener hijos menores",
                passed = passed,
                critical = true,
                message = if (passed) "Tienes hijos registrados" else "Este programa requiere tener hijos menores"
            )
        }

        if (req.discapacidad == true) {
            totalWeight += 40
            val passed = profile.tieneDiscapacidad
            if (passed) passedWeight += 40
            checks += EligibilityCheck(
                label = "Certificado de discapacidad",
                passed = passed,
                critical = true,
                message = if (passed) "Discapacidad registrada" else "Exclusivo para personas con discapacidad"
            )
        }

        if (req.tienePensionFormal == false) {
            totalWeight += 20
            val passed = !profile.tienePensionFormal
            if (passed) passedWeight += 20
            checks += EligibilityCheck(
                label = "Sin pensión formal",
                passed = passed,
                critical = false,
                message = if (passed) "No tienes pensión formal — cumples este requisito" else "Ya tienes una pensión formal activa"
            )
        }

        req.ingresoMaximoMensual?.let { max ->
            profile.ingresoMensualAprox?.let { ingreso ->
                totalWeight += 15
                val passed = ingreso <= max
                if (passed) passedWeight += 15
                checks += EligibilityCheck(
                    label = "Ingreso máximo: \$$max/mes",
                    passed = passed,
                    critical = false,
                    message = if (passed) "Tus ingresos están dentro del límite" else "Tus ingresos podrían exceder el límite"
                )
            }
        }

        if (totalWeight == 0) {
            return EligibilityResult(
                program = program,
                probability = 70,
                checks = listOf(EligibilityCheck("Criterios básicos", true, false, "Puedes aplicar a este programa")),
                isEligible = true
            )
        }

        val criticalFailed = checks.any { it.critical && !it.passed }
        if (criticalFailed) {
            return EligibilityResult(program = program, probability = 0, checks = checks, isEligible = false)
        }

        val probability = ((passedWeight.toDouble() / totalWeight) * 100).toInt()
        return EligibilityResult(
            program = program,
            probability = probability,
            checks = checks,
            isEligible = probability >= 60
        )
    }
}
