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
    val totalQuestions: Int = 6,
    val profile: UserProfile = UserProfile(),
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

    fun setNumeroHijos(n: Int) {
        _state.value = _state.value.copy(profile = _state.value.profile.copy(numeroHijos = n))
    }

    fun setDiscapacidad(v: Boolean) {
        _state.value = _state.value.copy(profile = _state.value.profile.copy(tieneDiscapacidad = v))
    }

    fun setPensionFormal(v: Boolean) {
        _state.value = _state.value.copy(profile = _state.value.profile.copy(tienePensionFormal = v))
    }

    fun setEstudia(v: Boolean) {
        _state.value = _state.value.copy(profile = _state.value.profile.copy(estudia = v))
    }

    fun setIngreso(ingreso: Double) {
        _state.value = _state.value.copy(profile = _state.value.profile.copy(ingresoMensualAprox = ingreso))
    }

    fun nextQuestion() {
        val current = _state.value.currentQuestion
        if (current < _state.value.totalQuestions - 1) {
            _state.value = _state.value.copy(currentQuestion = current + 1)
        } else {
            computeResults()
        }
    }

    fun previousQuestion() {
        val current = _state.value.currentQuestion
        if (current > 0) _state.value = _state.value.copy(currentQuestion = current - 1)
    }

    private fun computeResults() {
        val programs = engine.getEligiblePrograms(_state.value.profile)
        _state.value = _state.value.copy(eligiblePrograms = programs, diagnosisComplete = true)
    }
}
