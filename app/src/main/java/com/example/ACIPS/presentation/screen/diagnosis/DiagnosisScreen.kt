package com.example.acips.presentation.screen.diagnosis

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.acips.core.constants.AppColors
import com.example.acips.core.constants.AppRoutes
import com.example.acips.presentation.component.AcipsPrimaryButton
import com.example.acips.presentation.viewmodel.DiagnosisViewModel

private data class Question(val title: String, val emoji: String, val options: List<String>)

private val questions = listOf(
    Question("¿Cuántos años tienes?", "🎂",
        listOf("Menos de 18", "18–29 años", "30–64 años", "65 años o más")),
    Question("¿Cuántos hijos menores tienes?", "👨‍👩‍👧‍👦",
        listOf("Ninguno", "1 hijo", "2 hijos", "3 o más")),
    Question("¿Tienes alguna discapacidad permanente?", "♿",
        listOf("Sí, tengo discapacidad", "No")),
    Question("¿Recibes alguna pensión o jubilación formal?", "💰",
        listOf("Sí, recibo pensión", "No recibo pensión")),
    Question("¿Actualmente estudias?", "📚",
        listOf("Sí, estudio", "No estudio")),
    Question("¿Cuál es tu ingreso mensual aproximado?", "💵",
        listOf("Menos de \$3,000", "\$3,000 – \$6,000", "\$6,000 – \$15,000", "Más de \$15,000"))
)

@Composable
fun DiagnosisScreen(onNavigate: (String) -> Unit, vm: DiagnosisViewModel = hiltViewModel()) {
    val state by vm.state.collectAsState()

    LaunchedEffect(state.diagnosisComplete) {
        if (state.diagnosisComplete) onNavigate(AppRoutes.RESULTS)
    }

    Column(modifier = Modifier.fillMaxSize().background(AppColors.White)) {
        // Progress header
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { if (state.currentQuestion > 0) vm.previousQuestion() else onNavigate(AppRoutes.HOME) }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = AppColors.Primary)
                }
                Spacer(Modifier.weight(1f))
                Text(
                    "Pregunta ${state.currentQuestion + 1} de ${state.totalQuestions}",
                    fontSize = 13.sp, color = AppColors.TextSecondary
                )
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (state.currentQuestion + 1f) / state.totalQuestions },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                color = AppColors.Primary,
                trackColor = AppColors.PrimaryPale
            )
        }

        AnimatedContent(
            targetState = state.currentQuestion,
            transitionSpec = { slideInHorizontally { it } togetherWith slideOutHorizontally { -it } },
            label = "question"
        ) { qIndex ->
            val q = questions[qIndex]
            var selected by remember { mutableStateOf<Int?>(null) }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(24.dp))
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(AppColors.PrimaryPale),
                    contentAlignment = Alignment.Center
                ) {
                    Text(q.emoji, fontSize = 44.sp)
                }
                Spacer(Modifier.height(24.dp))
                Text(q.title, fontSize = 22.sp, fontWeight = FontWeight.SemiBold,
                    color = AppColors.TextPrimary, textAlign = TextAlign.Center)
                Spacer(Modifier.height(24.dp))

                q.options.forEachIndexed { i, option ->
                    val isSelected = selected == i
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) AppColors.PrimaryPale else AppColors.White)
                            .border(
                                width = if (isSelected) 2.dp else 1.5.dp,
                                color = if (isSelected) AppColors.Primary else AppColors.BorderLight,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { selected = i }
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            option, fontSize = 16.sp, color = AppColors.TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        if (isSelected) {
                            Box(
                                modifier = Modifier.size(20.dp).clip(RoundedCornerShape(10.dp))
                                    .background(AppColors.Primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("✓", color = Color.White, fontSize = 12.sp)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(32.dp))
                AcipsPrimaryButton(
                    text = if (qIndex < questions.size - 1) "Siguiente" else "Ver mis apoyos",
                    onClick = {
                        selected?.let { idx ->
                            applyAnswer(vm, qIndex, idx)
                            vm.nextQuestion()
                        }
                    },
                    enabled = selected != null
                )
                Spacer(Modifier.height(40.dp))
            }
        }
    }
}

private fun applyAnswer(vm: DiagnosisViewModel, questionIndex: Int, optionIndex: Int) {
    when (questionIndex) {
        0 -> vm.setEdad(when (optionIndex) { 0 -> 15; 1 -> 24; 2 -> 45; else -> 68 })
        1 -> vm.setNumeroHijos(when (optionIndex) { 0 -> 0; 1 -> 1; 2 -> 2; else -> 3 })
        2 -> vm.setDiscapacidad(optionIndex == 0)
        3 -> vm.setPensionFormal(optionIndex == 0)
        4 -> vm.setEstudia(optionIndex == 0)
        5 -> vm.setIngreso(when (optionIndex) { 0 -> 2000.0; 1 -> 4500.0; 2 -> 10000.0; else -> 20000.0 })
    }
}
