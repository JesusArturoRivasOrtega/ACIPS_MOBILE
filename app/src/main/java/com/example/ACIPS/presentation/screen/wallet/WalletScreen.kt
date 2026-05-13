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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
    LaunchedEffect(Unit) { visible = true; vm.loadDocuments() }

    val docs = vm.filteredDocuments
    val validCount = docs.count { it.status == DocumentStatus.VALID }

    Column(modifier = Modifier.fillMaxSize().background(AppColors.Background)) {
        // Header
        Box(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.linearGradient(listOf(AppColors.Primary, AppColors.PrimaryLight)))
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Mi Carpeta de Documentos", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Todos tus documentos validados con IA", color = Color.White.copy(0.85f), fontSize = 13.sp)
                // Stats row
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatPill("✅ $validCount Validados", AppColors.Success)
                    StatPill("⚠️ ${docs.count { it.status == DocumentStatus.WARNING }} Revisar", AppColors.Warning)
                    StatPill("📄 ${docs.count { it.status == DocumentStatus.PENDING }} Pendientes", AppColors.TextSecondary)
                }
            }
        }

        // Filter chips
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = state.filterStatus == null,
                onClick = { vm.setFilter(null) },
                label = { Text("Todos", fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AppColors.Primary,
                    selectedLabelColor = Color.White
                )
            )
            FilterChip(
                selected = state.filterStatus == DocumentStatus.VALID,
                onClick = { vm.setFilter(DocumentStatus.VALID) },
                label = { Text("Válidos", fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AppColors.Success,
                    selectedLabelColor = Color.White
                )
            )
            FilterChip(
                selected = state.filterStatus == DocumentStatus.WARNING,
                onClick = { vm.setFilter(DocumentStatus.WARNING) },
                label = { Text("Revisar", fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AppColors.Warning,
                    selectedLabelColor = Color.White
                )
            )
        }

        // Documents grid or loading/empty state
        when {
            state.isLoading -> {
                Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator(color = AppColors.Primary)
                        Text("Cargando documentos...", color = AppColors.TextSecondary, fontSize = 14.sp)
                    }
                }
            }
            docs.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(40.dp)
                    ) {
                        Text("📂", fontSize = 56.sp)
                        Text("Sin documentos aún", fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
                            color = AppColors.TextPrimary)
                        Text("Escanea tus documentos con el botón de abajo para empezar a construir tu carpeta digital.",
                            fontSize = 14.sp, color = AppColors.TextSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center, lineHeight = 20.sp)
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = { onNavigate(AppRoutes.SCANNER) },
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.PhotoCamera, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Escanear documento")
                        }
                    }
                }
            }
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    itemsIndexed(docs) { i, doc ->
                        AnimatedVisibility(
                            visible = visible,
                            enter = fadeIn(tween(250, i * 50)) + scaleIn(tween(250, i * 50), initialScale = 0.85f)
                        ) {
                            DocumentCard(doc = doc, onScan = { onNavigate(AppRoutes.SCANNER) })
                        }
                    }
                    item(span = { GridItemSpan(2) }) { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
private fun DocumentCard(doc: DocumentModel, onScan: () -> Unit) {
    val (iconBg, iconTint, borderColor) = documentColors(doc.status)
    val scale by animateFloatAsState(targetValue = 1f, animationSpec = spring(), label = "docCard")

    Card(
        modifier = Modifier.fillMaxWidth().scale(scale),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.White),
        border = BorderStroke(1.5.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(docEmoji(doc.type), fontSize = 20.sp)
                }
                DocumentStatusChip(status = doc.status)
            }
            Text(doc.type.displayName, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                color = AppColors.TextPrimary, lineHeight = 16.sp)
            Text(
                doc.notes ?: "Sin notas",
                fontSize = 11.sp, color = AppColors.TextSecondary, lineHeight = 14.sp
            )
            doc.lastValidated?.let {
                Text("Validado: ${formatShortDate(it)}", fontSize = 10.sp, color = AppColors.TextHint)
            }
            if (doc.status == DocumentStatus.PENDING || doc.status == DocumentStatus.WARNING) {
                Button(
                    onClick = onScan,
                    modifier = Modifier.fillMaxWidth().height(36.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (doc.status == DocumentStatus.WARNING) AppColors.Warning else AppColors.Primary,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.Filled.PhotoCamera, contentDescription = null,
                        modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Escanear", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun StatPill(text: String, color: Color) {
    Box(
        modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color.White.copy(0.2f))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(text, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

private fun documentColors(status: DocumentStatus): Triple<Color, Color, Color> = when (status) {
    DocumentStatus.VALID   -> Triple(AppColors.SuccessLight, AppColors.Success, AppColors.Success.copy(0.3f))
    DocumentStatus.WARNING -> Triple(AppColors.WarningLight, AppColors.Warning, AppColors.Warning.copy(0.3f))
    DocumentStatus.ERROR   -> Triple(AppColors.ErrorLight,   AppColors.Error,   AppColors.Error.copy(0.3f))
    DocumentStatus.PENDING -> Triple(AppColors.GrayLight,    AppColors.TextSecondary, AppColors.BorderLight)
}

private fun docEmoji(type: DocumentType) = when (type) {
    DocumentType.INE                    -> "🪪"
    DocumentType.CURP                   -> "🔢"
    DocumentType.ACTA_NACIMIENTO        -> "📜"
    DocumentType.COMPROBANTE_DOMICILIO  -> "🏠"
    DocumentType.CONSTANCIA_FISCAL      -> "🧾"
    DocumentType.PASAPORTE              -> "🛂"
    DocumentType.LICENCIA_CONDUCIR      -> "🚗"
    DocumentType.COMPROBANTE_INSCRIPCION-> "🎓"
    DocumentType.CERTIFICADO_DISCAPACIDAD -> "♿"
    DocumentType.ESTADO_CUENTA          -> "🏦"
    DocumentType.ESCRITURA              -> "📋"
    DocumentType.CONSTANCIA_TIERRA      -> "🌱"
    DocumentType.CONSTANCIA_INDIGENA    -> "🪶"
}

private fun formatShortDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM", Locale("es", "MX"))
    return sdf.format(Date(timestamp))
}
