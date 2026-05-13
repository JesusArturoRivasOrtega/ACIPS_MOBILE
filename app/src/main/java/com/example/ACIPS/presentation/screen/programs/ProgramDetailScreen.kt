package com.example.acips.presentation.screen.programs

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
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
import com.example.acips.data.model.Program
import com.example.acips.presentation.component.AcipsPrimaryButton
import com.example.acips.presentation.component.AcipsSecondaryButton
import com.example.acips.presentation.component.ProbabilityBadge
import com.example.acips.presentation.viewmodel.DiagnosisViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgramDetailScreen(
    programId: String,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
    vm: DiagnosisViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()
    val result = state.eligiblePrograms.find { it.program.id == programId }
    val program = result?.program

    if (program == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("😕", fontSize = 48.sp)
                Text("Programa no encontrado", color = AppColors.TextSecondary)
                AcipsPrimaryButton("Volver", onClick = onBack, modifier = Modifier.padding(horizontal = 40.dp))
            }
        }
        return
    }

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val headerScale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.92f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        label = "headerScale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .verticalScroll(rememberScrollState())
    ) {
        // Animated header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .scale(headerScale)
                .background(Brush.linearGradient(listOf(AppColors.Primary, AppColors.PrimaryLight)))
                .padding(top = 8.dp, bottom = 28.dp, start = 16.dp, end = 16.dp)
        ) {
            Column {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = Color.White)
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier.size(60.dp).clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(categoryEmoji(program.categoria), fontSize = 28.sp)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(program.nombre, color = Color.White, fontSize = 18.sp,
                            fontWeight = FontWeight.Bold, lineHeight = 22.sp)
                        Text(program.institucion, color = Color.White.copy(0.85f), fontSize = 13.sp)
                    }
                }
                if (result != null) {
                    Spacer(Modifier.height(16.dp))
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn() + slideInVertically { 30 }
                    ) {
                        ProbabilityBadge(result.probability)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Amount card
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(400, 100)) + slideInVertically(tween(400, 100)) { 40 }
        ) {
            program.monto?.let { monto ->
                if (monto > 0) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = AppColors.PrimaryPale),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Apoyo económico", fontSize = 12.sp, color = AppColors.PrimaryDark)
                                Text(
                                    "\$${"%.0f".format(monto)}",
                                    fontSize = 32.sp, fontWeight = FontWeight.Bold, color = AppColors.Primary
                                )
                                Text(
                                    "por ${periodicidadLabel(program.periodicidad)}",
                                    fontSize = 13.sp, color = AppColors.PrimaryDark
                                )
                            }
                            Box(
                                modifier = Modifier.size(56.dp).clip(CircleShape)
                                    .background(AppColors.Primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.AttachMoney, contentDescription = null,
                                    tint = Color.White, modifier = Modifier.size(32.dp))
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Descripción
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(400, 150)) + slideInVertically(tween(400, 150)) { 40 }
        ) {
            DetailCard(title = "¿En qué consiste?", icon = Icons.Outlined.Info) {
                Text(program.descripcion, fontSize = 15.sp, color = AppColors.TextPrimary, lineHeight = 22.sp,
                    modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp))
            }
        }

        Spacer(Modifier.height(12.dp))

        // Requisitos (checks)
        if (result != null) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(400, 200)) + slideInVertically(tween(400, 200)) { 40 }
            ) {
                DetailCard(title = "¿Cumples los requisitos?", icon = Icons.Outlined.CheckCircle) {
                    result.checks.forEachIndexed { i, check ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(24.dp).clip(CircleShape)
                                    .background(if (check.passed) AppColors.SuccessLight else AppColors.ErrorLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (check.passed) Icons.Filled.Check else Icons.Filled.Close,
                                    contentDescription = null,
                                    tint = if (check.passed) AppColors.Success else AppColors.Error,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Column(Modifier.weight(1f)) {
                                Text(check.label, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                                    color = AppColors.TextPrimary)
                                Text(check.message, fontSize = 12.sp, color = AppColors.TextSecondary)
                            }
                        }
                        if (i < result.checks.size - 1)
                            HorizontalDivider(color = AppColors.BorderLight,
                                modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Documentos requeridos
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(400, 250)) + slideInVertically(tween(400, 250)) { 40 }
        ) {
            DetailCard(title = "Documentos que necesitas", icon = Icons.Outlined.FolderOpen) {
                program.documentosRequeridos.forEachIndexed { i, doc ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.Description, contentDescription = null,
                            tint = AppColors.Primary, modifier = Modifier.size(18.dp))
                        Text(documentLabel(doc), fontSize = 14.sp, color = AppColors.TextPrimary,
                            modifier = Modifier.weight(1f))
                    }
                    if (i < program.documentosRequeridos.size - 1)
                        HorizontalDivider(color = AppColors.BorderLight,
                            modifier = Modifier.padding(horizontal = 16.dp))
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Dónde tramitar
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(400, 300)) + slideInVertically(tween(400, 300)) { 40 }
        ) {
            DetailCard(title = "Dónde tramitar", icon = Icons.Outlined.LocationOn) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(program.dondeTramitar, fontSize = 14.sp, color = AppColors.TextPrimary, lineHeight = 20.sp)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.Timer, contentDescription = null,
                            tint = AppColors.TextSecondary, modifier = Modifier.size(16.dp))
                        Text("Tiempo estimado: ${program.tiempoRespuestaDias} días hábiles",
                            fontSize = 12.sp, color = AppColors.TextSecondary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.EventAvailable, contentDescription = null,
                            tint = AppColors.TextSecondary, modifier = Modifier.size(16.dp))
                        Text("Vigencia: ${program.vigencia}", fontSize = 12.sp, color = AppColors.TextSecondary)
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // Action buttons
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(500, 350)) + slideInVertically(tween(500, 350)) { 60 }
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AcipsPrimaryButton(
                    text = "Revisar mis documentos",
                    onClick = { onNavigate(AppRoutes.checklist(program.id)) }
                )
                AcipsSecondaryButton(
                    text = "Ver oficinas cercanas",
                    onClick = { onNavigate(AppRoutes.MAP) }
                )
            }
        }

        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun DetailCard(title: String, icon: ImageVector, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(bottom = 8.dp)) {
            Icon(icon, contentDescription = null, tint = AppColors.Primary, modifier = Modifier.size(18.dp))
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextPrimary)
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(2.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.White),
            content = { Column(content = content) }
        )
    }
}

private fun categoryEmoji(categoria: String) = when (categoria) {
    "adultos_mayores" -> "👴"
    "educacion"       -> "📚"
    "salud"           -> "🏥"
    "discapacidad"    -> "♿"
    "campo"           -> "🌽"
    "mujeres"         -> "👩"
    "juventud"        -> "🧑"
    "vivienda"        -> "🏠"
    "microempresa"    -> "🏪"
    "indigenas"       -> "🪶"
    else              -> "🎁"
}

private fun periodicidadLabel(p: String) = when (p) {
    "mensual"      -> "mes"
    "bimestral"    -> "bimestre"
    "anual"        -> "año"
    "unico"        -> "pago único"
    "servicio"     -> "servicio gratuito"
    else           -> p
}

private fun documentLabel(key: String) = when (key) {
    "ine"                       -> "INE / Credencial de elector vigente"
    "curp"                      -> "CURP impresa y actualizada"
    "acta_nacimiento"           -> "Acta de nacimiento (original)"
    "comprobante_domicilio"     -> "Comprobante de domicilio (máx. 3 meses)"
    "certificado_discapacidad"  -> "Certificado de discapacidad (IMSS/ISSSTE)"
    "comprobante_inscripcion"   -> "Comprobante de inscripción escolar"
    "constancia_posesion_tierra"-> "Constancia de posesión de tierra"
    "escritura_o_posesion"      -> "Escritura o constancia de posesión del inmueble"
    "constancia_comunidad_indigena" -> "Constancia de pertenencia a comunidad indígena"
    else                        -> key.replace("_", " ").replaceFirstChar { it.uppercase() }
}
