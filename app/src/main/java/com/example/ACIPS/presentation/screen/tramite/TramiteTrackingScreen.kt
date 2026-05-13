package com.example.acips.presentation.screen.tramite

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.acips.core.constants.AppColors
import com.example.acips.core.constants.AppRoutes
import com.example.acips.data.model.HistorialEstado
import com.example.acips.data.model.Tramite
import com.example.acips.data.model.TramiteEstado
import com.example.acips.presentation.component.AcipsSecondaryButton
import com.example.acips.presentation.viewmodel.TramiteViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TramiteTrackingScreen(
    tramiteId: String?,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
    vm: TramiteViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()

    LaunchedEffect(tramiteId) {
        if (tramiteId != null) vm.selectTramite(tramiteId)
    }

    val selected = state.selectedTramite

    if (selected != null) {
        TramiteDetailView(tramite = selected, onBack = { vm.clearSelection() }, onNavigate = onNavigate)
    } else {
        TramiteListView(
            tramites = state.tramites,
            isLoading = state.isLoading,
            error = state.error,
            onSelect = { vm.selectTramite(it) },
            onBack = onBack
        )
    }
}

@Composable
private fun TramiteListView(
    tramites: List<Tramite>,
    isLoading: Boolean,
    error: String?,
    onSelect: (String) -> Unit,
    onBack: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Column(modifier = Modifier.fillMaxSize().background(AppColors.Background)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(AppColors.Primary, AppColors.PrimaryLight)))
                .padding(top = 8.dp, bottom = 24.dp)
        ) {
            Column {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atras", tint = Color.White)
                }
                Text("Mis tramites", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp))
                Text(
                    if (isLoading) "Cargando..." else "${tramites.size} en seguimiento",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when {
                isLoading -> {
                    Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AppColors.Primary)
                    }
                }
                error != null -> {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text(error, color = AppColors.TextSecondary, textAlign = TextAlign.Center)
                    }
                }
                tramites.isEmpty() -> {
                    Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Aun no tienes tramites iniciados", color = AppColors.TextSecondary, textAlign = TextAlign.Center)
                        }
                    }
                }
                else -> {
                    tramites.forEachIndexed { index, tramite ->
                        AnimatedVisibility(
                            visible = visible,
                            enter = fadeIn(tween(300, index * 80)) + slideInVertically(tween(300, index * 80)) { 40 }
                        ) {
                            TramiteCard(tramite = tramite, onClick = { onSelect(tramite.id) })
                        }
                    }
                }
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
private fun TramiteCard(tramite: Tramite, onClick: () -> Unit) {
    val (statusColor, statusBg) = tramiteColors(tramite.estado)
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.White)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(tramite.programaNombre, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextPrimary, lineHeight = 18.sp)
                    Text(tramite.dependencia, fontSize = 12.sp, color = AppColors.TextSecondary)
                }
                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = AppColors.TextSecondary, modifier = Modifier.size(20.dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(statusBg)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(tramite.estado.label, color = statusColor, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
                Text("Folio: ${tramite.folio.takeLast(8)}", fontSize = 11.sp, color = AppColors.TextHint)
            }
            val stepIndex = TramiteEstado.entries.indexOf(tramite.estado)
            val totalSteps = TramiteEstado.entries.size
            LinearProgressIndicator(
                progress = { (stepIndex + 1f) / totalSteps },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                color = statusColor,
                trackColor = statusBg
            )
        }
    }
}

@Composable
private fun TramiteDetailView(tramite: Tramite, onBack: () -> Unit, onNavigate: (String) -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val (statusColor, statusBg) = tramiteColors(tramite.estado)

    Column(modifier = Modifier.fillMaxSize().background(AppColors.Background)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(AppColors.Primary, AppColors.PrimaryLight)))
                .padding(top = 8.dp, bottom = 24.dp)
        ) {
            Column {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atras", tint = Color.White)
                }
                Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(tramite.programaNombre, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, lineHeight = 22.sp)
                    Text(tramite.dependencia, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Folio: ${tramite.folio}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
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

            AnimatedVisibility(visible = visible, enter = fadeIn() + slideInVertically { 30 }) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = statusBg)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(48.dp).clip(CircleShape).background(statusColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(tramiteEstadoEmoji(tramite.estado), fontSize = 18.sp)
                        }
                        Column {
                            Text("Estado actual", fontSize = 12.sp, color = statusColor.copy(alpha = 0.7f))
                            Text(tramite.estado.label, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = statusColor)
                            Text("Actualizado: ${formatDate(tramite.fechaActualizacion)}", fontSize = 12.sp, color = statusColor.copy(alpha = 0.7f))
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            AnimatedVisibility(visible = visible, enter = fadeIn(tween(400, 120)) + slideInVertically(tween(400, 120)) { 40 }) {
                Column {
                    Text("Historial del tramite", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextSecondary, modifier = Modifier.padding(bottom = 8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = AppColors.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            tramite.historialEstados.reversed().forEachIndexed { index, historial ->
                                TimelineRow(historial = historial, isLast = index == tramite.historialEstados.size - 1)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            AnimatedVisibility(visible = visible, enter = fadeIn(tween(400, 220)) + slideInVertically(tween(400, 220)) { 40 }) {
                Column {
                    Text("Documentos entregados", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextSecondary, modifier = Modifier.padding(bottom = 8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = AppColors.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (tramite.documentosValidados.isEmpty()) {
                                Text("Sin documentos registrados", fontSize = 13.sp, color = AppColors.TextSecondary)
                            } else {
                                tramite.documentosValidados.forEach { doc ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = AppColors.Success, modifier = Modifier.size(16.dp))
                                        Text(doc, fontSize = 13.sp, color = AppColors.TextPrimary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (tramite.estado == TramiteEstado.INFO_ADICIONAL) {
                Spacer(Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.WarningLight)
                ) {
                    Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Filled.Warning, contentDescription = null, tint = AppColors.Warning)
                        Text(
                            tramite.historialEstados.lastOrNull()?.nota ?: "Se requiere informacion adicional.",
                            fontSize = 13.sp,
                            color = AppColors.TextPrimary
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            AcipsSecondaryButton("Necesito ayuda con este tramite", onClick = { onNavigate(AppRoutes.CHATBOT) })
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun TimelineRow(historial: HistorialEstado, isLast: Boolean) {
    val (color, _) = tramiteColors(historial.estado)
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(32.dp)) {
            Box(
                modifier = Modifier.size(24.dp).clip(CircleShape).background(color),
                contentAlignment = Alignment.Center
            ) {
                Text(tramiteEstadoEmoji(historial.estado), fontSize = 10.sp)
            }
            if (!isLast) {
                Box(modifier = Modifier.width(2.dp).height(40.dp).background(AppColors.BorderLight))
            }
        }
        Column(modifier = Modifier.weight(1f).padding(start = 10.dp, bottom = if (!isLast) 16.dp else 0.dp)) {
            Text(historial.estado.label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextPrimary)
            Text(formatDate(historial.fecha), fontSize = 11.sp, color = AppColors.TextHint)
            if (historial.nota.isNotBlank()) {
                Text(historial.nota, fontSize = 12.sp, color = AppColors.TextSecondary)
            }
        }
    }
}

private fun tramiteColors(estado: TramiteEstado): Pair<Color, Color> = when (estado) {
    TramiteEstado.VALIDADO -> Pair(AppColors.Info, AppColors.InfoLight)
    TramiteEstado.PRESENTADO -> Pair(AppColors.Primary, AppColors.PrimaryPale)
    TramiteEstado.EN_REVISION -> Pair(AppColors.Warning, AppColors.WarningLight)
    TramiteEstado.INFO_ADICIONAL -> Pair(AppColors.Warning, AppColors.WarningLight)
    TramiteEstado.APROBADO -> Pair(AppColors.Success, AppColors.SuccessLight)
    TramiteEstado.RECHAZADO -> Pair(AppColors.Error, AppColors.ErrorLight)
}

private fun tramiteEstadoEmoji(estado: TramiteEstado): String = when (estado) {
    TramiteEstado.VALIDADO -> "OK"
    TramiteEstado.PRESENTADO -> "->"
    TramiteEstado.EN_REVISION -> "R"
    TramiteEstado.INFO_ADICIONAL -> "!"
    TramiteEstado.APROBADO -> "SI"
    TramiteEstado.RECHAZADO -> "NO"
}

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale("es", "MX"))
    return sdf.format(Date(timestamp))
}
