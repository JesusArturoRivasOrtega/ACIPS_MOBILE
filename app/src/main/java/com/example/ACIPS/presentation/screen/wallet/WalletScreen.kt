package com.example.acips.presentation.screen.wallet

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.acips.core.constants.AppColors
import com.example.acips.core.constants.AppRoutes
import com.example.acips.data.model.DocumentModel
import com.example.acips.data.model.DocumentStatus
import com.example.acips.data.model.DocumentType
import com.example.acips.presentation.component.DocumentStatusChip
import com.example.acips.presentation.viewmodel.WalletViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun WalletScreen(onNavigate: (String) -> Unit, vm: WalletViewModel = hiltViewModel()) {
    val state by vm.state.collectAsState()
    var visible by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<DocumentModel?>(null) }
    LaunchedEffect(Unit) { visible = true; vm.loadDocuments() }

    val docs = vm.filteredDocuments
    val validCount   = docs.count { it.status == DocumentStatus.VALID }
    val warningCount = docs.count { it.status == DocumentStatus.WARNING }
    val pendingCount = docs.count { it.status == DocumentStatus.PENDING }

    pendingDelete?.let { doc ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Borrar documento") },
            text = { Text("Se eliminara ${doc.type.displayName} de tu carpeta.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.deleteDocument(doc.id)
                        pendingDelete = null
                    }
                ) { Text("Borrar", color = AppColors.Error) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancelar") }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(AppColors.Background)) {
        // ── Header ──────────────────────────────────────────────────────────────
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
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Mi Carpeta",
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            "Documentos validados con IA",
                            color = Color.White.copy(0.78f),
                            fontSize = 13.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.FolderOpen,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                // Stats pills row
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatPill(
                        icon = "✅",
                        count = validCount,
                        label = "Válidos",
                        color = AppColors.Success
                    )
                    StatPill(
                        icon = "⚠️",
                        count = warningCount,
                        label = "Revisar",
                        color = AppColors.Warning
                    )
                    StatPill(
                        icon = "📄",
                        count = pendingCount,
                        label = "Pendientes",
                        color = Color.White
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        // ── Filter chips ─────────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                null to "Todos",
                DocumentStatus.VALID to "Válidos",
                DocumentStatus.WARNING to "Revisar",
                DocumentStatus.ERROR to "Error",
                DocumentStatus.PENDING to "Pendientes"
            ).forEach { (filterStatus, label) ->
                val isSelected = state.filterStatus == filterStatus
                val chipColor = when (filterStatus) {
                    DocumentStatus.VALID    -> AppColors.Success
                    DocumentStatus.WARNING  -> AppColors.Warning
                    DocumentStatus.ERROR    -> AppColors.Error
                    DocumentStatus.PENDING  -> AppColors.TextHint
                    null                    -> AppColors.Primary
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (isSelected) chipColor
                            else AppColors.White
                        )
                        .border(1.dp, if (isSelected) chipColor else AppColors.BorderLight, RoundedCornerShape(999.dp))
                        .clickable { vm.setFilter(filterStatus) }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        label,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) Color.White else AppColors.TextSecondary
                    )
                }
            }
        }

        state.error?.let { message ->
            Text(
                message,
                color = AppColors.Error,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        // ── Documents grid or states ───────────────────────────────────────────
        when {
            state.isLoading -> {
                Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(color = AppColors.Primary, strokeWidth = 3.dp)
                        Text("Cargando documentos...", color = AppColors.TextSecondary, fontSize = 14.sp)
                    }
                }
            }
            docs.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(40.dp)
                    ) {
                        Text("📂", fontSize = 64.sp)
                        Text(
                            "Sin documentos aún",
                            fontSize = 20.sp, fontWeight = FontWeight.Bold,
                            color = AppColors.TextPrimary
                        )
                        Text(
                            "Escanea tus documentos para construir tu carpeta digital.",
                            fontSize = 14.sp, color = AppColors.TextSecondary,
                            textAlign = TextAlign.Center, lineHeight = 20.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = { onNavigate(AppRoutes.SCANNER) },
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Filled.PhotoCamera, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Escanear documento", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    itemsIndexed(docs) { i, doc ->
                        AnimatedVisibility(
                            visible = visible,
                            enter = fadeIn(tween(280, i * 55)) + scaleIn(tween(280, i * 55), 0.85f)
                        ) {
                            DocumentCard(
                                doc = doc,
                                onScan = { onNavigate(AppRoutes.SCANNER) },
                                onDelete = { pendingDelete = doc }
                            )
                        }
                    }
                    item(span = { GridItemSpan(2) }) { Spacer(Modifier.height(90.dp)) }
                }
            }
        }
    }
}

@Composable
private fun DocumentCard(doc: DocumentModel, onScan: () -> Unit, onDelete: () -> Unit) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "docCardScale"
    )

    val (accentColor, bgGradient, borderColor) = docCardColors(doc.status)

    Card(
        modifier = Modifier.fillMaxWidth().scale(scale),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(0.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.5.dp, borderColor)
    ) {
        Box(modifier = Modifier.fillMaxWidth().background(Brush.verticalGradient(bgGradient))) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(accentColor.copy(0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(docEmoji(doc.type), fontSize = 22.sp)
                    }
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                            Icon(
                                Icons.Outlined.Delete,
                                contentDescription = "Borrar documento",
                                tint = AppColors.Error,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        DocumentStatusChip(status = doc.status)
                    }
                }

                Text(
                    doc.type.displayName,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary,
                    lineHeight = 16.sp
                )
                Text(
                    doc.notes ?: "Sin notas",
                    fontSize = 11.sp, color = AppColors.TextSecondary, lineHeight = 14.sp
                )

                doc.lastValidated?.let {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Filled.AccessTime, null,
                            tint = AppColors.TextHint,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            formatShortDate(it),
                            fontSize = 10.sp, color = AppColors.TextHint
                        )
                    }
                }

                if (doc.status == DocumentStatus.PENDING || doc.status == DocumentStatus.WARNING) {
                    Button(
                        onClick = onScan,
                        modifier = Modifier.fillMaxWidth().height(34.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentColor,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(Icons.Filled.PhotoCamera, null, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Escanear", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatPill(icon: String, count: Int, label: String, color: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(0.18f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(icon, fontSize = 12.sp)
        Text(
            "$count",
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            label,
            color = Color.White.copy(0.8f),
            fontSize = 11.sp
        )
    }
}

private fun docCardColors(status: DocumentStatus): Triple<Color, List<Color>, Color> = when (status) {
    DocumentStatus.VALID   -> Triple(AppColors.Success, listOf(AppColors.White, AppColors.SuccessLight), AppColors.Success.copy(0.3f))
    DocumentStatus.WARNING -> Triple(AppColors.Warning, listOf(AppColors.White, AppColors.WarningLight), AppColors.Warning.copy(0.3f))
    DocumentStatus.ERROR   -> Triple(AppColors.Error,   listOf(AppColors.White, AppColors.ErrorLight),   AppColors.Error.copy(0.3f))
    DocumentStatus.PENDING -> Triple(AppColors.TextHint, listOf(AppColors.White, AppColors.GrayLight),   AppColors.BorderLight)
}

private fun docEmoji(type: DocumentType) = when (type) {
    DocumentType.INE                      -> "🪪"
    DocumentType.CURP                     -> "🔢"
    DocumentType.ACTA_NACIMIENTO          -> "📜"
    DocumentType.COMPROBANTE_DOMICILIO    -> "🏠"
    DocumentType.CONSTANCIA_FISCAL        -> "🧾"
    DocumentType.PASAPORTE                -> "🛂"
    DocumentType.LICENCIA_CONDUCIR        -> "🚗"
    DocumentType.COMPROBANTE_INSCRIPCION  -> "🎓"
    DocumentType.CERTIFICADO_DISCAPACIDAD -> "♿"
    DocumentType.ESTADO_CUENTA            -> "🏦"
    DocumentType.ESCRITURA                -> "📋"
    DocumentType.CONSTANCIA_TIERRA        -> "🌱"
    DocumentType.CONSTANCIA_INDIGENA      -> "🪶"
}

private fun formatShortDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale("es", "MX"))
    return sdf.format(Date(timestamp))
}
