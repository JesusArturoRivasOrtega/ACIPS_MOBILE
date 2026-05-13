package com.example.acips.presentation.component

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.acips.core.constants.AppColors
import kotlinx.coroutines.delay

@Composable
fun AcipsPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "btnScale"
    )
    LaunchedEffect(pressed) {
        if (pressed) { delay(110); pressed = false }
    }

    val shimmerProgress by rememberInfiniteTransition(label = "btnShimmer").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerPos"
    )

    val gradient = if (enabled) Brush.linearGradient(
        colors = listOf(AppColors.PrimaryDark, AppColors.Primary, AppColors.PrimaryLight),
        start = Offset(0f, 0f),
        end = Offset(Float.POSITIVE_INFINITY, 0f)
    ) else Brush.linearGradient(listOf(Color(0xFFB0B0B0), Color(0xFFC8C8C8)))

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .scale(scale)
            .clip(RoundedCornerShape(18.dp))
            .background(gradient)
            .then(if (enabled) Modifier.clickable { pressed = true; onClick() } else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (enabled) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val sweepX = shimmerProgress * (size.width + 300f) - 150f
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        start = Offset(sweepX - 90f, 0f),
                        end = Offset(sweepX + 90f, size.height)
                    )
                )
            }
        }
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            letterSpacing = 0.4.sp
        )
    }
}

@Composable
fun AcipsSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "secBtnScale"
    )
    LaunchedEffect(pressed) {
        if (pressed) { delay(110); pressed = false }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .scale(scale)
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(listOf(AppColors.Primary, AppColors.PrimaryLight)),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable { pressed = true; onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = AppColors.Primary
        )
    }
}

@Composable
fun AcipsTextButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(onClick = onClick, modifier = modifier) {
        Text(
            text = text,
            color = AppColors.Primary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
