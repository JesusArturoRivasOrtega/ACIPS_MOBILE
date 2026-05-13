package com.example.acips.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.example.acips.data.model.EligibilityResult
import com.example.acips.data.model.UserProfile
import com.example.acips.service.EligibilityEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class DiagnosisState(
    val currentQuestion: Int = 0,
    val totalQuestions: Int = 10,
    val profile: UserProfile = UserProfile(),
    val answeredQuestions: Set<String> = emptySet(),
    val eligiblePrograms: List<EligibilityResult> = emptyList(),
    val diagnosisComplete: Boolean = false
)

@HiltViewModel
class DiagnosisViewModel @Inject constructor(
    private val engine: EligibilityEngine
) : ViewModel() {

    private val _state = MutableStateFlow(DiagnosisState())
    val state: StateFlow<DiagnosisState> = _state.asStateFlow()

    fun setEdad(edad: Int) {
        _state.value = _state.value.copy(profile = _state.value.profile.copy(edad = edad))
    }

    fun setSexo(sexo: String) {
        val current = _state.value.profile
        _state.value = _state.value.copy(
            profile = current.copy(
                sexo = sexo,
                jefaHogar = if (sexo == "F") current.jefaHogar else false
            )
        )
    }

    fun setViveZonaRural(v: Boolean) {
        val current = _state.value.profile
        _state.value = _state.value.copy(
            profile = current.copy(
                viveZonaRural = v,
                tieneTierraAgricola = if (v) current.tieneTierraAgricola else false,
                produceMaizFrijol = if (v) current.produceMaizFrijol else false
            )
        )
    }

    fun setSeguridadSocial(v: Boolean) {
        _state.value = _state.value.copy(
            profile = _state.value.profile.copy(
                tieneSeguridadSocial = v,
                tienePensionFormal = v
            )
        )
    }

    fun setNumeroHijos(n: Int) {
        val current = _state.value.profile
        _state.value = _state.value.copy(
            profile = current.copy(
                numeroHijos = n,
                tieneHijoMenor6 = if (n > 0) current.tieneHijoMenor6 else false,
                jefaHogar = if (n > 0 && current.sexo == "F") current.jefaHogar else false
            )
        )
    }

    fun setDiscapacidad(v: Boolean) {
        _state.value = _state.value.copy(profile = _state.value.profile.copy(tieneDiscapacidad = v))
    }

    fun setPensionFormal(v: Boolean) {
        _state.value = _state.value.copy(profile = _state.value.profile.copy(tienePensionFormal = v))
    }

    fun setEstudia(v: Boolean) {
        val current = _state.value.profile
        _state.value = _state.value.copy(
            profile = current.copy(
                estudia = v,
                nivelEducativoActual = if (v) current.nivelEducativoActual else ""
            )
        )
    }

    fun setNivelIngreso(nivel: String) {
        val ingreso = when (nivel) {
            "sin_ingreso" -> 0.0
            "muy_bajo" -> 2500.0
            "bajo" -> 5000.0
            "medio" -> 10000.0
            "alto" -> 20000.0
            else -> null
        }
        _state.value = _state.value.copy(
            profile = _state.value.profile.copy(
                nivelIngresoMensual = nivel,
                ingresoMensualAprox = ingreso
            )
        )
    }

    fun setSituacionLaboral(value: String) {
        val current = _state.value.profile
        val canHaveBusiness = value in setOf("empleado_informal", "independiente")
        _state.value = _state.value.copy(
            profile = current.copy(
                situacionLaboral = value,
                tieneMicronegocio = if (canHaveBusiness) current.tieneMicronegocio else false
            )
        )
    }

    fun setViviendaPrecaria(v: Boolean) {
        val current = _state.value.profile
        _state.value = _state.value.copy(
            profile = current.copy(
                viviendaPrecaria = v,
                recibioSubsidioVivienda = if (v) current.recibioSubsidioVivienda else false
            )
        )
    }

    fun setNivelEducativoActual(value: String) {
        _state.value = _state.value.copy(profile = _state.value.profile.copy(nivelEducativoActual = value))
    }

    fun setTierraAgricola(v: Boolean) {
        _state.value = _state.value.copy(profile = _state.value.profile.copy(tieneTierraAgricola = v))
    }

    fun setProduceMaizFrijol(v: Boolean) {
        _state.value = _state.value.copy(profile = _state.value.profile.copy(produceMaizFrijol = v))
    }

    fun setHijoMenor6(v: Boolean) {
        _state.value = _state.value.copy(profile = _state.value.profile.copy(tieneHijoMenor6 = v))
    }

    fun setJefaHogar(v: Boolean) {
        _state.value = _state.value.copy(profile = _state.value.profile.copy(jefaHogar = v))
    }

    fun setRecibioSubsidioVivienda(v: Boolean) {
        _state.value = _state.value.copy(profile = _state.value.profile.copy(recibioSubsidioVivienda = v))
    }

    fun setMicronegocio(v: Boolean) {
        _state.value = _state.value.copy(profile = _state.value.profile.copy(tieneMicronegocio = v))
    }

    fun nextQuestion(totalQuestions: Int) {
        val current = _state.value.currentQuestion
        if (current < totalQuestions - 1) {
            _state.value = _state.value.copy(
                currentQuestion = current + 1,
                totalQuestions = totalQuestions
            )
        } else {
            computeResults()
        }
    }

    fun previousQuestion() {
        val current = _state.value.currentQuestion
        if (current > 0) _state.value = _state.value.copy(currentQuestion = current - 1)
    }

    fun clampQuestion(totalQuestions: Int) {
        val safeTotal = totalQuestions.coerceAtLeast(1)
        val safeIndex = _state.value.currentQuestion.coerceAtMost(safeTotal - 1)
        if (safeIndex != _state.value.currentQuestion || safeTotal != _state.value.totalQuestions) {
            _state.value = _state.value.copy(currentQuestion = safeIndex, totalQuestions = safeTotal)
        }
    }

    fun markAnswered(questionId: String) {
        _state.value = _state.value.copy(
            answeredQuestions = _state.value.answeredQuestions + questionId
        )
    }

    private fun computeResults() {
        val programs = engine.getEligiblePrograms(_state.value.profile)
        _state.value = _state.value.copy(eligiblePrograms = programs, diagnosisComplete = true)
    }
}
