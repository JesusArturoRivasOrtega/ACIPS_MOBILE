package com.example.acips.presentation.screen.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.acips.data.model.DocumentStatus
import com.example.acips.data.model.Tramite
import com.example.acips.presentation.viewmodel.HomeViewModel
import kotlinx.coroutines.delay

private data class QuickAccess(val label: String, val icon: ImageVector, val bg: Color, val route: String)

private val quickAccesses = listOf(
    QuickAccess("Escanear doc.", Icons.Filled.DocumentScanner, AppColors.PrimaryPale, AppRoutes.SCANNER),
    QuickAccess("Asistente", Icons.Filled.Chat, Color(0xFFE8F0FE), AppRoutes.CHATBOT),
    QuickAccess("Mis docs", Icons.Filled.Folder, AppColors.SuccessLight, AppRoutes.WALLET),
    QuickAccess("Oficinas", Icons.Filled.Map, Color(0xFFF3E5F5), AppRoutes.MAP)
)

@Composable
fun HomeScreen(onNavigate: (String) -> Unit, vm: HomeViewModel = hiltViewModel()) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(80)
        visible = true
    }

    val state by vm.state.collectAsState()
    val displayName by vm.displayName.collectAsState()
    val avatarInitial by vm.avatarInitial.collectAsState()

    val validDocuments = state.documents.count { it.status == DocumentStatus.VALID }
    val reviewDocuments = state.documents.count {
        it.status == DocumentStatus.WARNING || it.status == DocumentStatus.ERROR
    }
    val latestTramite = state.tramites.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .verticalScroll(rememberScrollState())
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(350)) + slideInVertically(tween(350)) { -40 }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppColors.White)
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Hola, $displayName",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AppColors.TextPrimary
                    )
                    Text(
                        "Solo mostramos informacion real de tu cuenta",
                        fontSize = 14.sp,
                        color = AppColors.TextSecondary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Notifications, contentDescription = "Notificaciones", tint = AppColors.TextSecondary)
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(AppColors.Primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(avatarInitial, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(400, 100)) + scaleIn(tween(400, 100), initialScale = 0.92f)
        ) {
            when {
                state.isLoading -> LoadingCard()
                state.documents.isEmpty() && state.tramites.isEmpty() -> EmptyStateCard(
                    error = state.error,
                    onScan = { onNavigate(AppRoutes.SCANNER) }
                )
                else -> SummaryCard(
                    totalDocuments = state.documents.size,
                    validDocuments = validDocuments,
                    reviewDocuments = reviewDocuments,
                    latestTramite = latestTramite,
                    onOpenDocuments = { onNavigate(AppRoutes.WALLET) },
                    onOpenTramite = { latestTramite?.let { onNavigate(AppRoutes.tramite(it.id)) } }
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(300, 180)) + slideInHorizontally(tween(300, 180)) { -30 }
        ) {
            Text(
                "Accesos rapidos",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = AppColors.TextPrimary,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            quickAccesses.take(2).forEach { qa ->
                GlowQuickAccessCard(
                    qa = qa,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(qa.route) }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            quickAccesses.drop(2).forEach { qa ->
                GlowQuickAccessCard(
                    qa = qa,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(qa.route) }
                )
            }
        }

        if (reviewDocuments > 0 || latestTramite != null) {
            Spacer(Modifier.height(24.dp))
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(300, 260)) + slideInHorizontally(tween(300, 260)) { -30 }
            ) {
                Text(
                    "Alertas importantes",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.TextPrimary,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
        }

        if (reviewDocuments > 0) {
            AlertCard(
                text = "$reviewDocuments documento(s) requieren revision",
                urgency = "Revisar",
                urgencyColor = AppColors.Warning,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(8.dp))
        }

        latestTramite?.let {
            AlertCard(
                text = "Tienes un tramite activo: ${it.programaNombre}",
                urgency = it.estado.label,
                urgencyColor = AppColors.Primary,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        Spacer(Modifier.height(100.dp))
    }
}

@Composable
private fun LoadingCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.White)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = AppColors.Primary)
        }
    }
}

@Composable
private fun EmptyStateCard(error: String?, onScan: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.White)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Todo esta limpio", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
            Text(
                error ?: "La cuenta aun no tiene documentos, alertas ni tramites registrados. Cuando haya datos reales en la base, apareceran aqui.",
                fontSize = 14.sp,
                color = AppColors.TextSecondary,
                lineHeight = 20.sp
            )
            Button(onClick = onScan, shape = RoundedCornerShape(10.dp)) {
                Text("Escanear documento")
            }
        }
    }
}

@Composable
private fun SummaryCard(
    totalDocuments: Int,
    validDocuments: Int,
    reviewDocuments: Int,
    latestTramite: Tramite?,
    onOpenDocuments: () -> Unit,
    onOpenTramite: () -> Unit
) {
    val progress by animateFloatAsState(
        targetValue = if (totalDocuments == 0) 0f else validDocuments.toFloat() / totalDocuments,
        animationSpec = tween(700),
        label = "homeProgress"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.Primary)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Resumen real de tu cuenta", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("$validDocuments de $totalDocuments documentos validados", color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp)
            androidx.compose.material3.LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.3f)
            )
            if (reviewDocuments > 0) {
                Text("$reviewDocuments documento(s) requieren atencion", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onOpenDocuments,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = AppColors.Primary
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Ver documentos")
                }
                if (latestTramite != null) {
                    OutlinedButton(
                        onClick = onOpenTramite,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Ver tramite")
                    }
                }
            }
        }
    }
}

@Composable
private fun GlowQuickAccessCard(qa: QuickAccess, modifier: Modifier = Modifier, onClick: () -> Unit) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "quickAccessScale"
    )

    LaunchedEffect(pressed) {
        if (pressed) {
            delay(120)
            pressed = false
        }
    }

    Card(
        onClick = {
            pressed = true
            onClick()
        },
        modifier = modifier.scale(scale),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = qa.bg),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(AppColors.Primary.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(qa.icon, contentDescription = qa.label, tint = AppColors.Primary)
            }
            Text(qa.label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = AppColors.TextPrimary)
        }
    }
}

@Composable
private fun AlertCard(text: String, urgency: String, urgencyColor: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(40.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(urgencyColor)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text, fontSize = 13.sp, color = AppColors.TextPrimary, lineHeight = 18.sp)
                FilterChip(
                    selected = true,
                    onClick = {},
                    label = { Text(urgency, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = urgencyColor.copy(alpha = 0.12f),
                        selectedLabelColor = urgencyColor
                    )
                )
            }
        }
    }
}
