package com.example.acips.presentation.screen.diagnosis

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.acips.core.constants.AppColors
import com.example.acips.core.constants.AppRoutes
import com.example.acips.data.model.EligibilityResult
import com.example.acips.presentation.component.ProbabilityBadge
import com.example.acips.presentation.viewmodel.DiagnosisViewModel
import kotlinx.coroutines.delay

@Composable
fun ResultsScreen(onNavigate: (String) -> Unit, vm: DiagnosisViewModel = hiltViewModel()) {
    val state by vm.state.collectAsState()
    val programs = state.eligiblePrograms
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(60)
        visible = true
    }

    Column(modifier = Modifier.fillMaxSize().background(AppColors.Background)) {
        // Header — slides down + fades in
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { -50 }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(AppColors.Primary, AppColors.PrimaryLight)))
                    .padding(horizontal = 20.dp, vertical = 32.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Tus apoyos disponibles", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Encontramos ${programs.size} programas para tu perfil", color = Color.White.copy(0.9f), fontSize = 14.sp)
                        Text("🎉")
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (programs.isEmpty()) {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(400, 200)) + scaleIn(tween(400, 200), initialScale = 0.9f)
                ) {
                    Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("🔍", fontSize = 48.sp)
                            Text("Completa el diagnóstico para ver tus programas", color = AppColors.TextSecondary, fontSize = 15.sp)
                            Button(
                                onClick = { onNavigate(AppRoutes.DIAGNOSIS) },
                                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary)
                            ) { Text("Hacer diagnóstico") }
                        }
                    }
                }
            } else {
                programs.forEachIndexed { i, result ->
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn(tween(350, 120 + i * 70)) + slideInVertically(tween(350, 120 + i * 70)) { 50 }
                    ) {
                        ProgramCard(result = result, onClick = { onNavigate(AppRoutes.programDetail(result.program.id)) })
                    }
                }
            }
            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
private fun ProgramCard(result: EligibilityResult, onClick: () -> Unit) {
    val icon = categoryIcon(result.program.categoria)
    var pressed by remember { mutableStateOf(false) }
    val cardScale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "resultCardScale"
    )
    LaunchedEffect(pressed) {
        if (pressed) { delay(150); pressed = false }
    }

    Card(
        onClick = { pressed = true; onClick() },
        modifier = Modifier.fillMaxWidth().scale(cardScale),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.White)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.width(4.dp).height(80.dp).background(AppColors.Primary))
            Box(
                modifier = Modifier.padding(start = 14.dp).size(44.dp)
                    .clip(RoundedCornerShape(10.dp)).background(AppColors.PrimaryPale),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = AppColors.Primary, modifier = Modifier.size(24.dp))
            }
            Column(
                modifier = Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(result.program.nombre, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextPrimary, lineHeight = 18.sp)
                Text(result.program.institucion, fontSize = 12.sp, color = AppColors.TextSecondary)
                result.program.monto?.let { monto ->
                    if (monto > 0) Text(
                        "Hasta \$${"%.0f".format(monto)} / ${result.program.periodicidad}",
                        fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AppColors.PrimaryDark
                    )
                }
            }
            Column(
                modifier = Modifier.padding(end = 12.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ProbabilityBadge(result.probability)
                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = AppColors.TextSecondary)
            }
        }
    }
}

private fun categoryIcon(categoria: String): ImageVector = when (categoria) {
    "adultos_mayores" -> Icons.Outlined.ElderlyWoman
    "educacion"       -> Icons.Outlined.School
    "salud"           -> Icons.Outlined.HealthAndSafety
    "discapacidad"    -> Icons.Outlined.AccessibleForward
    "campo"           -> Icons.Outlined.Grass
    "mujeres"         -> Icons.Outlined.Female
    "juventud"        -> Icons.Outlined.Groups
    "vivienda"        -> Icons.Outlined.Home
    "microempresa"    -> Icons.Outlined.Store
    "indigenas"       -> Icons.Outlined.Public
    else              -> Icons.Outlined.CardGiftcard
}
