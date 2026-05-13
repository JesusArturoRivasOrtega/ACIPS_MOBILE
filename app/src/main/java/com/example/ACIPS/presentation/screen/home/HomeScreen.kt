package com.example.acips.presentation.screen.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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

private data class QuickAccess(
    val label: String,
    val icon: ImageVector,
    val gradientColors: List<Color>,
    val iconTint: Color,
    val route: String
)

private val quickAccesses = listOf(
    QuickAccess(
        "Escanear doc.", Icons.Filled.DocumentScanner,
        listOf(AppColors.PrimaryPale, Color(0xFFEDD5DE)),
        AppColors.Primary, AppRoutes.SCANNER
    ),
    QuickAccess(
        "Asistente IA", Icons.Filled.Chat,
        listOf(Color(0xFFE8F0FE), Color(0xFFD0E4FF)),
        Color(0xFF2979FF), AppRoutes.CHATBOT
    ),
    QuickAccess(
        "Mis docs", Icons.Filled.Folder,
        listOf(AppColors.SuccessLight, Color(0xFFCCF0E1)),
        AppColors.Success, AppRoutes.WALLET
    ),
    QuickAccess(
        "Oficinas", Icons.Filled.Map,
        listOf(Color(0xFFF3E5F5), Color(0xFFE4C8F0)),
        AppColors.TechPurple, AppRoutes.MAP
    )
)

@Composable
fun HomeScreen(onNavigate: (String) -> Unit, vm: HomeViewModel = hiltViewModel()) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(60); visible = true }

    val state       by vm.state.collectAsState()
    val displayName by vm.displayName.collectAsState()
    val avatarInitial by vm.avatarInitial.collectAsState()

    val validDocuments  = state.documents.count { it.status == DocumentStatus.VALID }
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
        // ── Rich gradient header ────────────────────────────────────────────────
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(350)) + slideInVertically(tween(350)) { -50 }
        ) {
            RichHeader(
                displayName = displayName,
                avatarInitial = avatarInitial,
                onNotificationsClick = {},
                onAvatarClick = {}
            )
        }

        Spacer(Modifier.height(20.dp))

        // ── Summary / Loading / Empty ───────────────────────────────────────────
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(400, 100)) + scaleIn(tween(400, 100), initialScale = 0.93f)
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

        Spacer(Modifier.height(28.dp))

        // ── Section header ─────────────────────────────────────────────────────
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(300, 160)) + slideInHorizontally(tween(300, 160)) { -30 }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(4.dp, 20.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(AppColors.Primary, AppColors.TechPurple)
                            )
                        )
                )
                Text(
                    "Accesos rápidos",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // ── Quick access grid ──────────────────────────────────────────────────
        quickAccesses.chunked(2).forEachIndexed { rowIdx, rowItems ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEachIndexed { colIdx, qa ->
                    val delayMs = (rowIdx * 2 + colIdx) * 60 + 200
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn(tween(300, delayMs)) + scaleIn(tween(300, delayMs), 0.85f),
                        modifier = Modifier.weight(1f)
                    ) {
                        QuickAccessCard(qa = qa, onClick = { onNavigate(qa.route) })
                    }
                }
            }
            if (rowIdx < quickAccesses.chunked(2).size - 1) Spacer(Modifier.height(12.dp))
        }

        // ── Alerts ─────────────────────────────────────────────────────────────
        if (reviewDocuments > 0 || latestTramite != null) {
            Spacer(Modifier.height(28.dp))
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(300, 300)) + slideInHorizontally(tween(300, 300)) { -30 }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(4.dp, 20.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Brush.verticalGradient(listOf(AppColors.Warning, AppColors.Error)))
                    )
                    Text(
                        "Alertas importantes",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        if (reviewDocuments > 0) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(300, 350)) + slideInHorizontally(tween(300, 350)) { 30 }
            ) {
                AlertCard(
                    text = "$reviewDocuments documento(s) requieren revisión",
                    urgency = "Revisar",
                    urgencyColor = AppColors.Warning,
                    icon = Icons.Filled.Warning,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
        }

        latestTramite?.let {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(300, 400)) + slideInHorizontally(tween(300, 400)) { 30 }
            ) {
                AlertCard(
                    text = "Trámite activo: ${it.programaNombre}",
                    urgency = it.estado.label,
                    urgencyColor = AppColors.Primary,
                    icon = Icons.Filled.Assignment,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }

        Spacer(Modifier.height(100.dp))
    }
}

@Composable
private fun RichHeader(
    displayName: String,
    avatarInitial: String,
    onNotificationsClick: () -> Unit,
    onAvatarClick: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "headerBlobs")
    val blob1X by infinite.animateFloat(-8f, 8f,
        infiniteRepeatable(tween(3200, easing = FastOutSlowInEasing), RepeatMode.Reverse), "hb1")
    val blob2Y by infinite.animateFloat(-10f, 10f,
        infiniteRepeatable(tween(2800, easing = FastOutSlowInEasing), RepeatMode.Reverse), "hb2")

    // Avatar pulse
    val avatarPulse by infinite.animateFloat(1f, 1.1f,
        infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse), "avPulse")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(
                Brush.linearGradient(
                    listOf(AppColors.PrimaryDark, AppColors.Primary, AppColors.PrimaryLight),
                    start = Offset(0f, 0f),
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                )
            )
    ) {
        // Background decorative blobs
        Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
            drawCircle(
                color = Color.White.copy(alpha = 0.07f),
                radius = 90.dp.toPx(),
                center = Offset(size.width * 0.15f + blob1X.dp.toPx(), size.height * 0.5f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.06f),
                radius = 70.dp.toPx(),
                center = Offset(size.width * 0.82f, size.height * 0.3f + blob2Y.dp.toPx())
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.04f),
                radius = 50.dp.toPx(),
                center = Offset(size.width * 0.55f, size.height * 0.85f)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Hola,",
                    fontSize = 15.sp,
                    color = Color.White.copy(0.8f),
                    fontWeight = FontWeight.Normal
                )
                Text(
                    displayName,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF4ADE80))
                    )
                    Text(
                        "Cuenta activa",
                        fontSize = 12.sp,
                        color = Color.White.copy(0.7f)
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Notification bell
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(0.18f))
                        .clickable { onNotificationsClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Notifications,
                        contentDescription = "Notificaciones",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Avatar with pulse ring
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .scale(avatarPulse)
                            .clip(CircleShape)
                            .background(Color.White.copy(0.2f))
                    )
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(AppColors.Gold, AppColors.GoldLight)
                                )
                            )
                            .clickable { onAvatarClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            avatarInitial,
                            color = AppColors.PrimaryDark,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingCard() {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = AppColors.Primary,
                modifier = Modifier.size(36.dp),
                strokeWidth = 3.dp
            )
        }
    }
}

@Composable
private fun EmptyStateCard(error: String?, onScan: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("📂", fontSize = 48.sp)
            Text(
                "Todo está limpio",
                fontSize = 18.sp, fontWeight = FontWeight.Bold,
                color = AppColors.TextPrimary
            )
            Text(
                error ?: "Aún no tienes documentos registrados. Escanea tu primer documento para comenzar.",
                fontSize = 14.sp,
                color = AppColors.TextSecondary,
                lineHeight = 20.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Button(
                onClick = onScan,
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Filled.PhotoCamera, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Escanear documento", fontWeight = FontWeight.SemiBold)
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
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "homeProgress"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .shadow(8.dp, RoundedCornerShape(24.dp), ambientColor = AppColors.ShadowPrimary, spotColor = AppColors.ShadowPrimary),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(AppColors.PrimaryDark, AppColors.Primary, AppColors.PrimaryLight),
                        start = Offset(0f, 0f),
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                    )
                )
        ) {
            // Decorative circles
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color.White.copy(0.06f),
                    radius = 70.dp.toPx(),
                    center = Offset(size.width * 0.85f, size.height * 0.2f)
                )
                drawCircle(
                    color = Color.White.copy(0.04f),
                    radius = 50.dp.toPx(),
                    center = Offset(size.width * 0.1f, size.height * 0.9f)
                )
            }

            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Resumen de tu cuenta",
                            color = Color.White.copy(0.8f),
                            fontSize = 12.sp
                        )
                        Text(
                            "Documentos validados",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    // Circular progress indicator
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(56.dp)) {
                        Canvas(modifier = Modifier.size(56.dp)) {
                            val stroke = Stroke(4.dp.toPx(), cap = StrokeCap.Round)
                            drawCircle(Color.White.copy(0.2f), style = stroke)
                            drawArc(
                                color = Color.White,
                                startAngle = -90f,
                                sweepAngle = 360f * progress,
                                useCenter = false,
                                style = stroke
                            )
                        }
                        Text(
                            "$validDocuments",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                // Progress bar
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "$validDocuments de $totalDocuments validados",
                            color = Color.White.copy(0.9f), fontSize = 13.sp
                        )
                        Text(
                            "${(progress * 100).toInt()}%",
                            color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = Color.White,
                        trackColor = Color.White.copy(0.25f)
                    )
                }

                if (reviewDocuments > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Filled.Warning, null,
                            tint = AppColors.GoldLight,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            "$reviewDocuments documento(s) requieren atención",
                            color = AppColors.GoldLight, fontSize = 12.sp
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onOpenDocuments,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = AppColors.Primary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Icon(Icons.Filled.Folder, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Ver docs", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    if (latestTramite != null) {
                        OutlinedButton(
                            onClick = onOpenTramite,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(40.dp),
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, Color.White)
                        ) {
                            Text(
                                "Ver trámite",
                                fontSize = 13.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickAccessCard(qa: QuickAccess, onClick: () -> Unit) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "qaScale"
    )
    LaunchedEffect(pressed) {
        if (pressed) { delay(130); pressed = false }
    }

    Card(
        onClick = { pressed = true; onClick() },
        modifier = Modifier.scale(scale),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(qa.gradientColors))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(qa.iconTint.copy(0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        qa.icon,
                        contentDescription = qa.label,
                        tint = qa.iconTint,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    qa.label,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.TextPrimary
                )
            }
        }
    }
}

@Composable
private fun AlertCard(
    text: String,
    urgency: String,
    urgencyColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(urgencyColor.copy(0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = urgencyColor, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(text, fontSize = 13.sp, color = AppColors.TextPrimary, lineHeight = 18.sp)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(urgencyColor.copy(0.12f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(urgency, fontSize = 11.sp, color = urgencyColor, fontWeight = FontWeight.SemiBold)
                }
            }
            Icon(Icons.Filled.ChevronRight, null, tint = AppColors.TextHint, modifier = Modifier.size(18.dp))
        }
    }
}
