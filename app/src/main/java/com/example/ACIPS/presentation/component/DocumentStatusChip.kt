package com.example.acips.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.acips.core.constants.AppColors
import com.example.acips.data.model.DocumentStatus

@Composable
fun DocumentStatusChip(status: DocumentStatus, modifier: Modifier = Modifier) {
    val (bgColor, textColor, label, icon) = when (status) {
        DocumentStatus.VALID   -> ChipData(AppColors.SuccessLight, AppColors.Success, "Listo", Icons.Filled.Check)
        DocumentStatus.WARNING -> ChipData(AppColors.WarningLight, AppColors.Warning, "Revisar", Icons.Filled.Warning)
        DocumentStatus.ERROR   -> ChipData(AppColors.ErrorLight, AppColors.Error, "Error", Icons.Outlined.Cancel)
        DocumentStatus.PENDING -> ChipData(AppColors.GrayLight, AppColors.TextSecondary, "Pendiente", Icons.Outlined.HourglassEmpty)
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = textColor, modifier = Modifier.size(13.dp))
        Text(label, color = textColor, fontSize = 12.sp)
    }
}

private data class ChipData(
    val bg: Color,
    val text: Color,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
