package com.example.acips.presentation.screen.diagnosis

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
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
    val state    by vm.state.collectAsState()
    val programs = state.eligiblePrograms
    var visible  by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { delay(60); visible = true }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
    ) {
        // ── Header ──────────────────────────────────────────────────────────────
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { -60 }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(AppColors.PrimaryDark, AppColors.Primary, AppColors.PrimaryLight),
                            start = Offset(0f, 0f),
                            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                        )
                    )
                    .padding(horizontal = 22.dp, vertical = 28.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.CardGiftcard,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column {
                            Text(
                                "Tus apoyos",
                                color = Color.White.copy(0.8f),
                                fontSize = 13.sp
                            )
                            Text(
                                "Programas disponibles",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    if (programs.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White.copy(0.2f))
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("🎉", fontSize = 14.sp)
                            Text(
                                "${programs.size} programas encontrados para tu perfil",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // ── Content ─────────────────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (programs.isEmpty()) {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(400, 200)) + scaleIn(tween(400, 200), 0.88f)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = AppColors.White),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text("🔍", fontSize = 56.sp)
                            Text(
                                "Completa el diagnóstico para ver tus programas",
                                color = AppColors.TextSecondary,
                                fontSize = 15.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Button(
                                onClick = { onNavigate(AppRoutes.DIAGNOSIS) },
                                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Hacer diagnóstico", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                programs.forEachIndexed { i, result ->
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn(tween(350, 100 + i * 80)) +
                                slideInVertically(tween(350, 100 + i * 80)) { 60 }
                    ) {
                        ProgramCard(result = result, index = i) {
                            onNavigate(AppRoutes.programDetail(result.program.id))
                        }
                    }
                }
            }
            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
private fun ProgramCard(result: EligibilityResult, index: Int, onClick: () -> Unit) {
    val icon = categoryIcon(result.program.categoria)
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "progCardScale"
    )
    LaunchedEffect(pressed) {
        if (pressed) { delay(150); pressed = false }
    }

    // Alternate gradient accents per card
    val accentGradient = when (index % 4) {
        0 -> listOf(AppColors.Primary, AppColors.PrimaryLight)
        1 -> listOf(AppColors.TechPurple, AppColors.PrimaryLight)
        2 -> listOf(AppColors.Primary, AppColors.TechPurple)
        else -> listOf(AppColors.Gold, AppColors.Primary)
    }

    Card(
        onClick = { pressed = true; onClick() },
        modifier = Modifier.fillMaxWidth().scale(scale),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.White)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            // Gradient left border
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(96.dp)
                    .background(Brush.verticalGradient(accentGradient))
            )

            Spacer(Modifier.width(12.dp))

            // Icon
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(accentGradient[0].copy(0.12f), accentGradient[1].copy(0.18f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = accentGradient[0],
                    modifier = Modifier.size(26.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    result.program.nombre,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary,
                    lineHeight = 18.sp
                )
                Text(
                    result.program.institucion,
                    fontSize = 12.sp,
                    color = AppColors.TextSecondary
                )
                result.program.monto?.let { monto ->
                    if (monto > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Filled.AttachMoney, null,
                                tint = AppColors.Success,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                "Hasta \$${"%.0f".format(monto)} / ${result.program.periodicidad}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.Success
                            )
                        }
                    }
                }
                ProbabilityBadge(result.probability)
            }

            // Arrow
            Box(
                modifier = Modifier
                    .padding(end = 14.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(AppColors.PrimaryPale),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = AppColors.Primary,
                    modifier = Modifier.size(20.dp)
                )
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
