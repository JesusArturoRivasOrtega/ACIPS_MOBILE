package com.example.acips.presentation.screen.visit

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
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
import com.example.acips.core.constants.AppColors
import com.example.acips.core.constants.AppRoutes
import com.example.acips.presentation.component.AcipsPrimaryButton

@Composable
private fun AnimatedCheck(visible: Boolean) {
    AnimatedVisibility(visible = visible, enter = scaleIn(), exit = scaleOut()) {
        Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
    }
}

private data class VisitItem(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val critical: Boolean = false
)

private val visitItems = listOf(
    VisitItem(Icons.Filled.Badge,       "INE / Credencial de elector",       "Original + 1 copia fotostática", critical = true),
    VisitItem(Icons.Filled.Person,      "CURP impresa",                      "Puedes imprimirla en gob.mx/curp", critical = true),
    VisitItem(Icons.Filled.Article,     "Acta de nacimiento",                "Original y copia (puede ser digital)", critical = true),
    VisitItem(Icons.Filled.HomeWork,    "Comprobante de domicilio",          "No mayor a 3 meses (luz, agua, teléfono)"),
    VisitItem(Icons.Filled.Phone,       "Teléfono con batería cargada",      "Para recibir el folio de confirmación"),
    VisitItem(Icons.Filled.LocalCafe,   "Algo para comer y beber",           "Las filas pueden ser largas — ¡prepárate!"),
    VisitItem(Icons.Filled.AccessTime,  "Llegar temprano (antes de las 8am)","Los módulos llenan rápido los primeros turnos"),
    VisitItem(Icons.Filled.ContentCopy, "Trae copias de todo",               "Llevar 2 juegos de copias de cada documento")
)

private val tips = listOf(
    "Llega 30 minutos antes del horario de apertura",
    "Viste ropa cómoda — el proceso puede durar 2-3 horas",
    "Si eres adulto mayor, pide la fila preferencial en la entrada",
    "Guarda el folio que te den — es tu comprobante oficial",
    "Si te piden más documentos, no te rindas — ve otro día con los faltantes"
)

@Composable
fun PrepareVisitScreen(
    programId: String,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
    var checkedItems by remember { mutableStateOf(setOf<Int>()) }
    var visible by remember { mutableStateOf(false) }
    var tramiteStarted by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { visible = true }

    val progress = if (visitItems.isEmpty()) 0f else checkedItems.size.toFloat() / visitItems.size
    val allReady = visitItems.indices.filter { visitItems[it].critical }.all { it in checkedItems }

    val progressAnim by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "progress"
    )

    Column(modifier = Modifier.fillMaxSize().background(AppColors.Background)) {
        // Animated header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(AppColors.Primary, AppColors.PrimaryLight)))
                .padding(top = 8.dp, bottom = 24.dp)
        ) {
            Column {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = Color.White)
                }
                Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Prepara tu visita", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Marca todo lo que tienes listo antes de salir", color = Color.White.copy(0.85f), fontSize = 14.sp)
                    Spacer(Modifier.height(4.dp))
                    // Progress bar
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("${checkedItems.size} de ${visitItems.size} listos", color = Color.White.copy(0.9f), fontSize = 12.sp)
                            Text("${(progressAnim * 100).toInt()}%", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(
                            progress = { progressAnim },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = Color.White,
                            trackColor = Color.White.copy(0.3f)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(16.dp))

            // Checklist items
            Text("Lista de verificación", fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                color = AppColors.TextSecondary, modifier = Modifier.padding(bottom = 8.dp))

            visitItems.forEachIndexed { i, item ->
                val isChecked = i in checkedItems
                val scale by animateFloatAsState(
                    targetValue = if (isChecked) 1.02f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "scale_$i"
                )

                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(300, i * 60)) + slideInHorizontally(tween(300, i * 60)) { -40 }
                ) {
                    Card(
                        onClick = {
                            checkedItems = if (isChecked) checkedItems - i else checkedItems + i
                        },
                        modifier = Modifier.fillMaxWidth().scale(scale).padding(bottom = 8.dp),
                        shape = RoundedCornerShape(14.dp),
                        elevation = CardDefaults.cardElevation(if (isChecked) 0.dp else 2.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                isChecked && item.critical -> AppColors.SuccessLight
                                isChecked                  -> Color(0xFFF0FFF4)
                                item.critical              -> AppColors.White
                                else                       -> AppColors.White
                            }
                        ),
                        border = if (isChecked) BorderStroke(1.5.dp, if (item.critical) AppColors.Success else AppColors.Success.copy(0.5f)) else null
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Checkbox
                            Box(
                                modifier = Modifier.size(24.dp).clip(CircleShape)
                                    .background(if (isChecked) AppColors.Success else AppColors.BorderLight),
                                contentAlignment = Alignment.Center
                            ) {
                                AnimatedCheck(visible = isChecked)
                            }
                            // Icon
                            Box(
                                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp))
                                    .background(if (isChecked) AppColors.Success.copy(0.12f) else AppColors.PrimaryPale),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(item.icon, contentDescription = null,
                                    tint = if (isChecked) AppColors.Success else AppColors.Primary,
                                    modifier = Modifier.size(20.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(item.title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                                        color = if (isChecked) AppColors.Success else AppColors.TextPrimary)
                                    if (item.critical) {
                                        Box(
                                            modifier = Modifier.clip(RoundedCornerShape(4.dp))
                                                .background(AppColors.Error).padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text("Obligatorio", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Text(item.subtitle, fontSize = 12.sp, color = AppColors.TextSecondary, lineHeight = 16.sp)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Tips section
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(400, 500)) + slideInVertically(tween(400, 500)) { 40 }
            ) {
                Column {
                    Text("💡 Consejos para tu visita", fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                        color = AppColors.TextSecondary, modifier = Modifier.padding(bottom = 8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = AppColors.InfoLight),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            tips.forEach { tip ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("•", color = AppColors.Info, fontWeight = FontWeight.Bold)
                                    Text(tip, fontSize = 13.sp, color = AppColors.TextPrimary, lineHeight = 18.sp)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }

        // Sticky bottom
        Box(
            modifier = Modifier.fillMaxWidth().background(AppColors.White)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!allReady) {
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = AppColors.WarningLight),
                        elevation = CardDefaults.cardElevation(0.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Warning, contentDescription = null,
                                tint = AppColors.Warning, modifier = Modifier.size(16.dp))
                            Text("Aún faltan documentos obligatorios",
                                fontSize = 12.sp, color = AppColors.Warning, fontWeight = FontWeight.Medium)
                        }
                    }
                }
                AcipsPrimaryButton(
                    text = if (allReady) "✅ ¡Todo listo! Iniciar trámite" else "Ver oficinas cercanas",
                    onClick = {
                        if (allReady) {
                            tramiteStarted = true
                            onNavigate(AppRoutes.MAP)
                        } else {
                            onNavigate(AppRoutes.MAP)
                        }
                    }
                )
            }
        }
    }
}
