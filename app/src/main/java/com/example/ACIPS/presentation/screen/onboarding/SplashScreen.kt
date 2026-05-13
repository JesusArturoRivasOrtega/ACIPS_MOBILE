package com.example.acips.presentation.screen.onboarding

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.acips.core.constants.AppColors
import com.example.acips.core.constants.AppRoutes
import kotlinx.coroutines.delay
import com.example.acips.R
import androidx.compose.ui.unit.dp


@Composable
fun SplashScreen(onNavigate: (String) -> Unit) {
    val scale = remember { Animatable(0.6f) }
    val subtitleAlpha = remember { Animatable(0f) }
    val shieldAlpha = remember { Animatable(0f) }

    // Pulsing glow behind shield
    val pulseScale by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    LaunchedEffect(Unit) {
        // Shield icon pops in
        shieldAlpha.animateTo(1f, tween(200))
        // Logo scales up with bounce
        scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        // Subtitle fades in
        subtitleAlpha.animateTo(1f, tween(500))
        delay(1600)
        onNavigate(AppRoutes.ONBOARDING)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(AppColors.Primary, AppColors.PrimaryLight))),
        contentAlignment = Alignment.Center
    ) {
        // Soft pulsing ring behind the shield
        Box(
            modifier = Modifier
                .size(120.dp)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.08f))
                .align(Alignment.Center)
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.scale(scale.value)
        ) {
            // Shield emoji with fade-in
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Logo ACIPS",
                modifier = Modifier
                    .size(300.dp)
                    .alpha(shieldAlpha.value)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "ACIPS",
                color = AppColors.White,
                fontSize = 52.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp
            )
            // Subtitle fades in after logo bounce
            Text(
                text = "Tu derecho, en tus manos",
                color = AppColors.White.copy(alpha = 0.9f * subtitleAlpha.value),
                fontSize = 16.sp,
                fontStyle = FontStyle.Italic,
                modifier = Modifier.alpha(subtitleAlpha.value)
            )
        }

        // Loading dots at the bottom
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 56.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val infiniteTransition = rememberInfiniteTransition(label = "dots")
            (0..2).forEach { i ->
                val dotAlpha by infiniteTransition.animateFloat(
                    initialValue = 0.25f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(500, delayMillis = i * 160, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "dot$i"
                )
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = dotAlpha))
                )
            }
        }
    }
}
