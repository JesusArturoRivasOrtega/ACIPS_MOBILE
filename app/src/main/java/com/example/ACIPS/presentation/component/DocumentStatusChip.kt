package com.example.acips.presentation.component

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.acips.core.constants.AppColors
import com.example.acips.data.model.DocumentStatus

@Composable
fun DocumentStatusChip(status: DocumentStatus, modifier: Modifier = Modifier) {
    val data = when (status) {
        DocumentStatus.VALID   -> ChipData(
            bgGradient = listOf(AppColors.Success.copy(0.15f), AppColors.SuccessLight),
            borderColor = AppColors.Success.copy(0.35f),
            iconColor   = AppColors.Success,
            label = "Listo",
            icon  = Icons.Filled.Check
        )
        DocumentStatus.WARNING -> ChipData(
            bgGradient = listOf(AppColors.Warning.copy(0.15f), AppColors.WarningLight),
            borderColor = AppColors.Warning.copy(0.35f),
            iconColor   = AppColors.Warning,
            label = "Revisar",
            icon  = Icons.Filled.Warning
        )
        DocumentStatus.ERROR   -> ChipData(
            bgGradient = listOf(AppColors.Error.copy(0.15f), AppColors.ErrorLight),
            borderColor = AppColors.Error.copy(0.35f),
            iconColor   = AppColors.Error,
            label = "Error",
            icon  = Icons.Outlined.Cancel
        )
        DocumentStatus.PENDING -> ChipData(
            bgGradient = listOf(AppColors.GrayLight, AppColors.GrayLight),
            borderColor = AppColors.BorderLight,
            iconColor   = AppColors.TextHint,
            label = "Pendiente",
            icon  = Icons.Outlined.HourglassEmpty
        )
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Brush.linearGradient(data.bgGradient))
            .border(1.dp, data.borderColor, RoundedCornerShape(999.dp))
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            data.icon,
            contentDescription = null,
            tint = data.iconColor,
            modifier = Modifier.size(12.dp)
        )
        Text(
            data.label,
            color = data.iconColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private data class ChipData(
    val bgGradient: List<Color>,
    val borderColor: Color,
    val iconColor: Color,
    val label: String,
    val icon: ImageVector
)
