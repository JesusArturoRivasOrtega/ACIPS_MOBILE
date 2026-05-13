package com.example.acips.presentation.screen.checklist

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.acips.core.constants.AppColors
import com.example.acips.core.constants.AppRoutes
import com.example.acips.data.model.DocumentStatus
import com.example.acips.presentation.component.AcipsPrimaryButton
import com.example.acips.presentation.component.DocumentStatusChip
import com.example.acips.presentation.viewmodel.ChecklistDocumentUi
import com.example.acips.presentation.viewmodel.ChecklistViewModel

@Composable
fun ChecklistScreen(
    programId: String,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
    vm: ChecklistViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()

    LaunchedEffect(programId) {
        vm.load(programId)
    }

    val validCount = state.documents.count { it.status == DocumentStatus.VALID }
    val total = state.documents.size
    val progress = if (total == 0) 0f else validCount.toFloat() / total
    val allDone = total > 0 && validCount == total

    Column(modifier = Modifier.fillMaxSize().background(AppColors.Background)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.White)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atras", tint = AppColors.TextPrimary)
            }
            Column {
                Text("Mis documentos", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextPrimary)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(AppColors.PrimaryPale)
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        state.programName.ifBlank { "Programa" },
                        color = AppColors.Primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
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
            Spacer(Modifier.height(20.dp))

            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = AppColors.Primary)
                    }
                }
                state.error != null -> {
                    Text(state.error ?: "", fontSize = 14.sp, color = AppColors.TextSecondary)
                }
                else -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = AppColors.White),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Avance documental real", fontSize = 13.sp, color = AppColors.TextSecondary)
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp)),
                                color = AppColors.Primary,
                                trackColor = AppColors.BorderLight
                            )
                            Text(
                                "$validCount de $total documentos listos",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.Primary
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    state.documents.forEach { item ->
                        DocumentRow(item = item, onScan = { onNavigate(AppRoutes.SCANNER) })
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.White)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            AcipsPrimaryButton(
                text = if (allDone) "Preparar mi visita" else "Preparar mi visita (faltan ${total - validCount} docs)",
                onClick = { if (allDone) onNavigate(AppRoutes.prepareVisit(programId)) },
                enabled = allDone
            )
        }
    }
}

@Composable
private fun DocumentRow(item: ChecklistDocumentUi, onScan: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(1.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val iconBg = when (item.status) {
                DocumentStatus.VALID -> AppColors.SuccessLight
                DocumentStatus.WARNING -> AppColors.WarningLight
                DocumentStatus.ERROR -> AppColors.ErrorLight
                DocumentStatus.PENDING -> AppColors.GrayLight
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Description,
                    contentDescription = null,
                    tint = when (item.status) {
                        DocumentStatus.VALID -> AppColors.Success
                        DocumentStatus.WARNING -> AppColors.Warning
                        DocumentStatus.ERROR -> AppColors.Error
                        DocumentStatus.PENDING -> AppColors.TextSecondary
                    },
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(item.type.displayName, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextPrimary)
                Text(item.detail, fontSize = 12.sp, color = AppColors.TextSecondary)
            }
            if (item.status == DocumentStatus.PENDING || item.status == DocumentStatus.WARNING || item.status == DocumentStatus.ERROR) {
                IconButton(onClick = onScan, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Filled.PhotoCamera, contentDescription = "Escanear", tint = AppColors.Primary)
                }
            }
            DocumentStatusChip(status = item.status)
        }
    }
}
