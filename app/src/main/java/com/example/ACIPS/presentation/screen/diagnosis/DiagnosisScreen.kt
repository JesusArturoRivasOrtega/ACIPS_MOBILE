package com.example.acips.presentation.screen.diagnosis

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AccessibleForward
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Grass
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Store
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.acips.core.constants.AppColors
import com.example.acips.core.constants.AppRoutes
import com.example.acips.data.model.UserProfile
import com.example.acips.presentation.component.AcipsPrimaryButton
import com.example.acips.presentation.viewmodel.DiagnosisViewModel

private enum class AnswerKind { NUMBER, SINGLE, YES_NO }

private data class AnswerOption(val label: String, val value: String)

private data class DiagnosisQuestion(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val kind: AnswerKind,
    val options: List<AnswerOption> = emptyList(),
    val helper: String? = null
)

private val incomeOptions = listOf(
    AnswerOption("sin_ingreso", "sin_ingreso"),
    AnswerOption("muy_bajo", "muy_bajo"),
    AnswerOption("bajo", "bajo"),
    AnswerOption("medio", "medio"),
    AnswerOption("alto", "alto")
)

private val laborOptions = listOf(
    AnswerOption("empleado_formal", "empleado_formal"),
    AnswerOption("empleado_informal", "empleado_informal"),
    AnswerOption("desempleado", "desempleado"),
    AnswerOption("independiente", "independiente")
)

private val educationOptions = listOf(
    AnswerOption("primaria", "primaria"),
    AnswerOption("secundaria", "secundaria"),
    AnswerOption("media_superior", "media_superior"),
    AnswerOption("superior", "superior")
)

@Composable
fun DiagnosisScreen(onNavigate: (String) -> Unit, vm: DiagnosisViewModel = hiltViewModel()) {
    val state by vm.state.collectAsState()
    val profile = state.profile
    val answeredQuestions = state.answeredQuestions
    val questions = remember(profile) { buildQuestions(profile) }
    val questionIndex = state.currentQuestion.coerceAtMost(questions.lastIndex.coerceAtLeast(0))
    val question = questions[questionIndex]

    LaunchedEffect(questions.size) {
        vm.clampQuestion(questions.size)
    }

    LaunchedEffect(state.diagnosisComplete) {
        if (state.diagnosisComplete) onNavigate(AppRoutes.RESULTS)
    }

    Column(modifier = Modifier.fillMaxSize().background(AppColors.Background)) {
        DiagnosisTopBar(
            current = questionIndex + 1,
            total = questions.size,
            onBack = { if (questionIndex > 0) vm.previousQuestion() else onNavigate(AppRoutes.HOME) }
        )

        AnimatedContent(
            targetState = question,
            transitionSpec = { slideInHorizontally { it / 2 } + fadeIn() togetherWith slideOutHorizontally { -it / 2 } + fadeOut() },
            label = "diagnosisQuestion"
        ) { currentQuestion ->
            QuestionStep(
                question = currentQuestion,
                profile = profile,
                answeredQuestions = answeredQuestions,
                isLast = questionIndex == questions.lastIndex,
                onAnswer = { value -> applyAnswer(vm, currentQuestion.id, value) },
                onNext = { vm.nextQuestion(questions.size) }
            )
        }
    }
}

@Composable
private fun DiagnosisTopBar(current: Int, total: Int, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.linearGradient(listOf(AppColors.PrimaryDark, AppColors.PrimaryLight)))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atras", tint = Color.White)
            }
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text("Diagnostico de apoyos", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Pregunta $current de $total", color = Color.White.copy(alpha = 0.78f), fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        LinearProgressIndicator(
            progress = { current.toFloat() / total.toFloat() },
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(999.dp)),
            color = AppColors.GoldLight,
            trackColor = Color.White.copy(alpha = 0.22f)
        )
    }
}

@Composable
private fun QuestionStep(
    question: DiagnosisQuestion,
    profile: UserProfile,
    answeredQuestions: Set<String>,
    isLast: Boolean,
    onAnswer: (String) -> Unit,
    onNext: () -> Unit
) {
    val currentValue = answerValue(question.id, profile, answeredQuestions)
    var numberText by remember(question.id, currentValue) {
        mutableStateOf(if (question.kind == AnswerKind.NUMBER) currentValue else "")
    }
    val canContinue = when (question.kind) {
        AnswerKind.NUMBER -> numberText.toIntOrNull() != null && numberText.toInt() >= 0
        AnswerKind.SINGLE, AnswerKind.YES_NO -> currentValue.isNotBlank()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(AppColors.PrimaryPale, AppColors.White)
                    )
                )
                .border(BorderStroke(1.dp, AppColors.Primary.copy(alpha = 0.12f)), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(question.icon, contentDescription = null, tint = AppColors.Primary, modifier = Modifier.size(40.dp))
        }

        Spacer(Modifier.height(20.dp))
        Text(
            question.title,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            color = AppColors.TextPrimary,
            textAlign = TextAlign.Center,
            lineHeight = 29.sp
        )
        question.helper?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, fontSize = 13.sp, color = AppColors.TextHint, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(24.dp))

        when (question.kind) {
            AnswerKind.NUMBER -> NumberAnswer(
                value = numberText,
                onValueChange = {
                    numberText = it.filter(Char::isDigit).take(3)
                    numberText.toIntOrNull()?.let { n -> onAnswer(n.toString()) }
                }
            )
            AnswerKind.YES_NO -> YesNoAnswer(
                selected = currentValue,
                onSelect = onAnswer
            )
            AnswerKind.SINGLE -> OptionList(
                options = question.options,
                selected = currentValue,
                onSelect = onAnswer
            )
        }

        Spacer(Modifier.height(28.dp))
        AcipsPrimaryButton(
            text = if (isLast) "Ver mis apoyos" else "Siguiente",
            enabled = canContinue,
            onClick = {
                if (question.kind == AnswerKind.NUMBER) {
                    numberText.toIntOrNull()?.let { onAnswer(it.toString()) }
                }
                onNext()
            }
        )
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun NumberAnswer(value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        textStyle = LocalTextStyle.current.copy(fontSize = 22.sp, fontWeight = FontWeight.SemiBold),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AppColors.Primary,
            unfocusedBorderColor = AppColors.BorderLight,
            focusedContainerColor = AppColors.White,
            unfocusedContainerColor = AppColors.White,
            cursorColor = AppColors.Primary
        )
    )
}

@Composable
private fun YesNoAnswer(selected: String, onSelect: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        AnswerChip("Si", "true", selected, onSelect, Modifier.weight(1f))
        AnswerChip("No", "false", selected, onSelect, Modifier.weight(1f))
    }
}

@Composable
private fun OptionList(options: List<AnswerOption>, selected: String, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, option ->
            OptionRow(option = option, selected = selected == option.value, onClick = { onSelect(option.value) })
            AnimatedVisibility(visible = index < options.lastIndex) {
                HorizontalDivider(color = AppColors.BorderLight.copy(alpha = 0.55f))
            }
        }
    }
}

@Composable
private fun AnswerChip(label: String, value: String, selected: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    FilterChip(
        selected = selected == value,
        onClick = { onSelect(value) },
        modifier = modifier.height(52.dp),
        label = {
            Text(label, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = AppColors.Primary,
            selectedLabelColor = Color.White,
            containerColor = AppColors.White,
            labelColor = AppColors.TextPrimary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected == value,
            borderColor = AppColors.BorderLight,
            selectedBorderColor = AppColors.Primary,
            borderWidth = 1.dp,
            selectedBorderWidth = 1.dp
        )
    )
}

@Composable
private fun OptionRow(option: AnswerOption, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick),
        color = if (selected) AppColors.PrimaryPale else AppColors.White,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) AppColors.Primary else AppColors.BorderLight)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(18.dp).clip(CircleShape)
                    .background(if (selected) AppColors.Primary else AppColors.GrayLight),
                contentAlignment = Alignment.Center
            ) {
                if (selected) Box(Modifier.size(7.dp).clip(CircleShape).background(Color.White))
            }
            Text(option.label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextPrimary)
        }
    }
}

private fun buildQuestions(profile: UserProfile): List<DiagnosisQuestion> = buildList {
    add(DiagnosisQuestion("edad", "Cuantos anos tienes?", Icons.Outlined.Groups, AnswerKind.NUMBER))
    add(DiagnosisQuestion("sexo", "Cual es tu sexo?", Icons.Outlined.Person, AnswerKind.SINGLE, listOf(AnswerOption("M", "M"), AnswerOption("F", "F"))))
    add(DiagnosisQuestion("rural", "Vives en zona rural?", Icons.Outlined.Grass, AnswerKind.YES_NO))
    add(DiagnosisQuestion("seguridad_social", "Tienes seguridad social IMSS o ISSSTE?", Icons.Outlined.HealthAndSafety, AnswerKind.YES_NO))
    add(DiagnosisQuestion("ingreso", "Cual es tu nivel de ingreso mensual?", Icons.Outlined.CardGiftcard, AnswerKind.SINGLE, incomeOptions))
    add(DiagnosisQuestion("discapacidad", "Tienes alguna discapacidad?", Icons.Outlined.AccessibleForward, AnswerKind.YES_NO))
    add(DiagnosisQuestion("estudia", "Estudias actualmente?", Icons.Outlined.School, AnswerKind.YES_NO))
    add(DiagnosisQuestion("situacion_laboral", "Cual es tu situacion laboral?", Icons.Outlined.Store, AnswerKind.SINGLE, laborOptions))
    add(DiagnosisQuestion("hijos", "Cuantos hijos menores de 18 anos tienes?", Icons.Outlined.Groups, AnswerKind.NUMBER))
    add(DiagnosisQuestion("vivienda_precaria", "Tu vivienda es precaria o de autoconstruccion?", Icons.Outlined.Home, AnswerKind.YES_NO))

    if (profile.estudia) {
        add(DiagnosisQuestion("nivel_educativo", "Que nivel educativo cursas actualmente?", Icons.Outlined.School, AnswerKind.SINGLE, educationOptions))
    }
    if (profile.viveZonaRural) {
        add(DiagnosisQuestion("tierra_agricola", "Tienes tierra agricola?", Icons.Outlined.Grass, AnswerKind.YES_NO))
        add(DiagnosisQuestion("produce_maiz_frijol", "Produces maiz o frijol?", Icons.Outlined.Grass, AnswerKind.YES_NO))
    }
    if (profile.numeroHijos > 0) {
        add(DiagnosisQuestion("hijo_menor_6", "Tienes algun hijo menor de 6 anos?", Icons.Outlined.Groups, AnswerKind.YES_NO))
    }
    if (profile.sexo == "F" && profile.numeroHijos > 0) {
        add(DiagnosisQuestion("jefa_hogar", "Eres jefa de hogar o el unico sustento del hogar?", Icons.Outlined.Person, AnswerKind.YES_NO))
    }
    if (profile.viviendaPrecaria) {
        add(DiagnosisQuestion("subsidio_vivienda", "Has recibido antes un subsidio de vivienda?", Icons.Outlined.Home, AnswerKind.YES_NO))
    }
    if (profile.situacionLaboral in setOf("empleado_informal", "independiente")) {
        add(DiagnosisQuestion("micronegocio", "Tienes un micronegocio o actividad propia?", Icons.Outlined.Store, AnswerKind.YES_NO))
    }
}

private fun answerValue(id: String, profile: UserProfile, answeredQuestions: Set<String>): String = when (id) {
    "edad" -> profile.edad.takeIf { it > 0 || id in answeredQuestions }?.toString().orEmpty()
    "sexo" -> profile.sexo
    "rural" -> boolValue(profile.viveZonaRural, id in answeredQuestions)
    "seguridad_social" -> boolValue(profile.tieneSeguridadSocial, id in answeredQuestions)
    "ingreso" -> profile.nivelIngresoMensual
    "discapacidad" -> boolValue(profile.tieneDiscapacidad, id in answeredQuestions)
    "estudia" -> boolValue(profile.estudia, id in answeredQuestions)
    "situacion_laboral" -> profile.situacionLaboral
    "hijos" -> if (id in answeredQuestions) profile.numeroHijos.toString() else ""
    "vivienda_precaria" -> boolValue(profile.viviendaPrecaria, id in answeredQuestions)
    "nivel_educativo" -> profile.nivelEducativoActual
    "tierra_agricola" -> boolValue(profile.tieneTierraAgricola, id in answeredQuestions)
    "produce_maiz_frijol" -> boolValue(profile.produceMaizFrijol, id in answeredQuestions)
    "hijo_menor_6" -> boolValue(profile.tieneHijoMenor6, id in answeredQuestions)
    "jefa_hogar" -> boolValue(profile.jefaHogar, id in answeredQuestions)
    "subsidio_vivienda" -> boolValue(profile.recibioSubsidioVivienda, id in answeredQuestions)
    "micronegocio" -> boolValue(profile.tieneMicronegocio, id in answeredQuestions)
    else -> ""
}

private fun boolValue(value: Boolean, answered: Boolean): String = when {
    !answered -> ""
    value -> "true"
    else -> "false"
}

private fun applyAnswer(vm: DiagnosisViewModel, id: String, value: String) {
    when (id) {
        "edad" -> vm.setEdad(value.toIntOrNull() ?: 0)
        "sexo" -> vm.setSexo(value)
        "rural" -> vm.setViveZonaRural(value.toBoolean())
        "seguridad_social" -> vm.setSeguridadSocial(value.toBoolean())
        "ingreso" -> vm.setNivelIngreso(value)
        "discapacidad" -> vm.setDiscapacidad(value.toBoolean())
        "estudia" -> vm.setEstudia(value.toBoolean())
        "situacion_laboral" -> vm.setSituacionLaboral(value)
        "hijos" -> vm.setNumeroHijos(value.toIntOrNull() ?: 0)
        "vivienda_precaria" -> vm.setViviendaPrecaria(value.toBoolean())
        "nivel_educativo" -> vm.setNivelEducativoActual(value)
        "tierra_agricola" -> vm.setTierraAgricola(value.toBoolean())
        "produce_maiz_frijol" -> vm.setProduceMaizFrijol(value.toBoolean())
        "hijo_menor_6" -> vm.setHijoMenor6(value.toBoolean())
        "jefa_hogar" -> vm.setJefaHogar(value.toBoolean())
        "subsidio_vivienda" -> vm.setRecibioSubsidioVivienda(value.toBoolean())
        "micronegocio" -> vm.setMicronegocio(value.toBoolean())
    }
    vm.markAnswered(id)
}
