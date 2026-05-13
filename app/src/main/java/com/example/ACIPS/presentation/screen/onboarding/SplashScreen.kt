package com.example.acips.presentation.screen.onboarding

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.acips.R
import com.example.acips.core.constants.AppColors
import com.example.acips.core.constants.AppRoutes
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onNavigate: (String) -> Unit) {
    val logoScale    = remember { Animatable(0.5f) }
    val logoAlpha    = remember { Animatable(0f) }
    val subtitleAlpha = remember { Animatable(0f) }

    // Infinite animations
    val infinite = rememberInfiniteTransition(label = "splash")

    // 3 expanding ripple rings with staggered delay
    val ring1 by infinite.animateFloat(0f, 1f,
        infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Restart), "r1")
    val ring2 by infinite.animateFloat(0f, 1f,
        infiniteRepeatable(tween(2000, delayMillis = 666, easing = FastOutSlowInEasing), RepeatMode.Restart), "r2")
    val ring3 by infinite.animateFloat(0f, 1f,
        infiniteRepeatable(tween(2000, delayMillis = 1333, easing = FastOutSlowInEasing), RepeatMode.Restart), "r3")

    // Rotating comet ring
    val cometAngle by infinite.animateFloat(0f, 360f,
        infiniteRepeatable(tween(3200, easing = LinearEasing), RepeatMode.Restart), "comet")

    // Gentle floating for logo
    val floatY by infinite.animateFloat(-6f, 6f,
        infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse), "floatY")

    // Particle dots
    val p1 by infinite.animateFloat(0f, 1f, infiniteRepeatable(tween(1800, delayMillis = 0), RepeatMode.Reverse), "p1")
    val p2 by infinite.animateFloat(0f, 1f, infiniteRepeatable(tween(1800, delayMillis = 300), RepeatMode.Reverse), "p2")
    val p3 by infinite.animateFloat(0f, 1f, infiniteRepeatable(tween(1800, delayMillis = 600), RepeatMode.Reverse), "p3")
    val p4 by infinite.animateFloat(0f, 1f, infiniteRepeatable(tween(1800, delayMillis = 900), RepeatMode.Reverse), "p4")
    val p5 by infinite.animateFloat(0f, 1f, infiniteRepeatable(tween(1800, delayMillis = 1200), RepeatMode.Reverse), "p5")

    LaunchedEffect(Unit) {
        logoAlpha.animateTo(1f, tween(220))
        logoScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        subtitleAlpha.animateTo(1f, tween(500))
        delay(1500)
        onNavigate(AppRoutes.ONBOARDING)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF3A0014),
                        AppColors.Primary,
                        Color(0xFF3D0F4F)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Full-screen Canvas: ripple rings + comet + floating particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.43f
            val baseR = minOf(size.width, size.height) * 0.38f

            // Expanding ripple rings
            listOf(ring1, ring2, ring3).forEach { p ->
                val r = baseR * (0.28f + p * 0.72f)
                val alpha = (1f - p) * 0.25f
                drawCircle(
                    color = Color.White.copy(alpha = alpha),
                    radius = r,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }

            // Rotating comet ring
            rotate(cometAngle, Offset(cx, cy)) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent,
                            Color.White.copy(0.9f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy)
                    ),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(cx - baseR * 0.82f, cy - baseR * 0.82f),
                    size = androidx.compose.ui.geometry.Size(baseR * 1.64f, baseR * 1.64f),
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Floating particles
            val particles = listOf(
                Triple(cx - baseR * 0.7f, cy - baseR * 0.9f, p1),
                Triple(cx + baseR * 0.75f, cy - baseR * 0.6f, p2),
                Triple(cx - baseR * 0.85f, cy + baseR * 0.5f, p3),
                Triple(cx + baseR * 0.6f, cy + baseR * 0.85f, p4),
                Triple(cx - baseR * 0.15f, cy - baseR * 1.1f, p5),
            )
            particles.forEach { (px, py, pAlpha) ->
                drawCircle(
                    color = Color.White.copy(alpha = 0.15f + pAlpha * 0.45f),
                    radius = 4.dp.toPx() * (0.6f + pAlpha * 0.6f),
                    center = Offset(px, py)
                )
            }
        }

        // Logo + text column (floats gently)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .offset(y = floatY.dp)
                .scale(logoScale.value)
                .alpha(logoAlpha.value)
        ) {
            // Glow halo behind logo
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(210.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(Color.White.copy(0.18f), Color.Transparent),
                                radius = 105.dp.value * 3f
                            )
                        )
                )
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "Logo ACIPS",
                    modifier = Modifier.size(190.dp)
                )
            }

            Text(
                text = "ACIPS",
                color = AppColors.White,
                fontSize = 52.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 6.sp
            )
            Text(
                text = "Tu derecho, en tus manos",
                color = Color.White.copy(alpha = subtitleAlpha.value * 0.9f),
                fontSize = 15.sp,
                fontStyle = FontStyle.Italic,
                letterSpacing = 0.5.sp,
                modifier = Modifier.alpha(subtitleAlpha.value)
            )
        }

        // Animated loading dots at bottom
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 60.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            val dotTransition = rememberInfiniteTransition(label = "dots")
            (0..2).forEach { i ->
                val dotScale by dotTransition.animateFloat(
                    initialValue = 0.6f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        tween(500, delayMillis = i * 170, easing = FastOutSlowInEasing),
                        RepeatMode.Reverse
                    ),
                    label = "dot$i"
                )
                val dotAlpha by dotTransition.animateFloat(
                    initialValue = 0.3f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        tween(500, delayMillis = i * 170),
                        RepeatMode.Reverse
                    ),
                    label = "dotA$i"
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .scale(dotScale)
                        .clip(CircleShape)
                        .alpha(dotAlpha)
                        .background(Color.White)
                )
            }
        }
    }
}
