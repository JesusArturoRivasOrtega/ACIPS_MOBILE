package com.example.acips.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.acips.core.constants.AppColors

@Composable
fun ProbabilityBadge(probability: Int, modifier: Modifier = Modifier) {
    val bg = when {
        probability >= 85 -> AppColors.SuccessLight
        probability >= 65 -> AppColors.WarningLight
        else              -> AppColors.ErrorLight
    }
    val text = when {
        probability >= 85 -> AppColors.Success
        probability >= 65 -> AppColors.Warning
        else              -> AppColors.Error
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text("$probability% de aprobación", color = text, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}
