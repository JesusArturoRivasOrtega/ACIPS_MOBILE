package com.example.acips.presentation.component

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.acips.core.constants.AppColors

@Composable
fun ProbabilityBadge(probability: Int, modifier: Modifier = Modifier) {
    val (accent, bgLight) = when {
        probability >= 85 -> AppColors.Success to AppColors.SuccessLight
        probability >= 65 -> AppColors.Warning to AppColors.WarningLight
        else              -> AppColors.Error   to AppColors.ErrorLight
    }

    val animatedProgress by animateFloatAsState(
        targetValue = probability / 100f,
        animationSpec = tween(900, easing = FastOutSlowInEasing),
        label = "probProgress"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Brush.linearGradient(listOf(bgLight, accent.copy(0.18f))))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Tiny arc progress circle
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(22.dp)) {
                Canvas(modifier = Modifier.size(22.dp)) {
                    val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(
                        color = accent.copy(0.2f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = stroke
                    )
                    drawArc(
                        color = accent,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        style = stroke
                    )
                }
                Text(
                    "$probability",
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
            Text(
                "% aprobación",
                color = accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
