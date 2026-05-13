package com.example.acips.presentation.screen.onboarding

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.acips.R
import com.example.acips.core.constants.AppColors
import com.example.acips.core.constants.AppRoutes
import com.example.acips.presentation.component.AcipsPrimaryButton
import com.example.acips.presentation.component.AcipsTextButton
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource

private data class OnboardingPage(
    val title: String,
    val subtitle: String,
    val emoji: String? = null,
    val imageRes: Int? = null,
    val gradientColors: List<Color>,
    val accentColor: Color
)

private val pages = listOf(
    OnboardingPage(
        title = "ACIPS",
        subtitle = "Tu derecho, en tus manos",
        imageRes = R.drawable.logo,
        gradientColors = listOf(Color(0xFF3A0014), AppColors.Primary, Color(0xFF3D0F4F)),
        accentColor = Color.White
    ),
    OnboardingPage(
        title = "Conoce tus derechos",
        subtitle = "Descubre todos los apoyos del gobierno a los que tienes derecho según tu perfil.",
        emoji = "🎯",
        gradientColors = listOf(Color(0xFF0F2A5E), Color(0xFF1A4A8A), Color(0xFF2260B0)),
        accentColor = Color(0xFF64B5F6)
    ),
    OnboardingPage(
        title = "Sin rechazos, sin filas",
        subtitle = "Valida tus documentos con IA antes de salir de casa. Llega preparado, una sola vez.",
        emoji = "✅",
        gradientColors = listOf(Color(0xFF0A3D2E), Color(0xFF1B6B4A), Color(0xFF2D9E6B)),
        accentColor = Color(0xFF80E0B0)
    )
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(onNavigate: (String) -> Unit) {
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            OnboardingPageContent(pages[page])
        }

        // Controls overlay
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp, vertical = 44.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Animated indicator dots
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(pages.size) { i ->
                    val isActive = i == pagerState.currentPage
                    val width by animateDpAsState(
                        targetValue = if (isActive) 28.dp else 8.dp,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "dotW$i"
                    )
                    val alpha by animateFloatAsState(
                        targetValue = if (isActive) 1f else 0.4f,
                        animationSpec = tween(250),
                        label = "dotA$i"
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(width)
                            .clip(RoundedCornerShape(4.dp))
                            .alpha(alpha)
                            .background(Color.White)
                    )
                }
            }

            if (pagerState.currentPage < pages.size - 1) {
                AcipsPrimaryButton(
                    text = "Continuar",
                    onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) } }
                )
            } else {
                AcipsPrimaryButton(
                    text = "Comenzar ahora",
                    onClick = { onNavigate(AppRoutes.LOGIN) }
                )
                AcipsTextButton(
                    text = "Ya tengo cuenta",
                    onClick = { onNavigate(AppRoutes.LOGIN) }
                )
            }
        }
    }
}

@Composable
private fun OnboardingPageContent(page: OnboardingPage) {
    val infinite = rememberInfiniteTransition(label = "blobs")

    // Floating blobs animation
    val blob1Y by infinite.animateFloat(-20f, 20f,
        infiniteRepeatable(tween(3200, easing = FastOutSlowInEasing), RepeatMode.Reverse), "b1y")
    val blob2Y by infinite.animateFloat(15f, -15f,
        infiniteRepeatable(tween(2800, easing = FastOutSlowInEasing), RepeatMode.Reverse), "b2y")
    val blob3X by infinite.animateFloat(-12f, 12f,
        infiniteRepeatable(tween(3600, easing = FastOutSlowInEasing), RepeatMode.Reverse), "b3x")
    val blob1Scale by infinite.animateFloat(0.85f, 1.15f,
        infiniteRepeatable(tween(3000, easing = FastOutSlowInEasing), RepeatMode.Reverse), "b1s")
    val blob2Scale by infinite.animateFloat(1.1f, 0.8f,
        infiniteRepeatable(tween(2500, easing = FastOutSlowInEasing), RepeatMode.Reverse), "b2s")

    // Content entrance scale
    val contentScale = remember { Animatable(0.9f) }
    val contentAlpha = remember { Animatable(0f) }
    LaunchedEffect(page) {
        contentScale.snapTo(0.88f)
        contentAlpha.snapTo(0f)
        coroutineScope {
            launch { contentScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy)) }
            contentAlpha.animateTo(1f, tween(380))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(page.gradientColors)),
        contentAlignment = Alignment.Center
    ) {
        // Decorative blobs in background
        Box(
            modifier = Modifier
                .offset(x = (-60).dp, y = (blob1Y - 100).dp)
                .size(200.dp)
                .scale(blob1Scale)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Color.White.copy(0.12f), Color.Transparent)
                    )
                )
        )
        Box(
            modifier = Modifier
                .offset(x = 80.dp, y = (blob2Y + 120).dp)
                .size(160.dp)
                .scale(blob2Scale)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(page.accentColor.copy(0.2f), Color.Transparent)
                    )
                )
        )
        Box(
            modifier = Modifier
                .offset(x = blob3X.dp, y = 180.dp)
                .size(120.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Color.White.copy(0.08f), Color.Transparent)
                    )
                )
        )

        // Content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .padding(bottom = 160.dp)
                .scale(contentScale.value)
                .alpha(contentAlpha.value)
        ) {
            // Illustration
            if (page.imageRes != null) {
                Box(contentAlignment = Alignment.Center) {
                    // Glow behind image
                    Box(
                        modifier = Modifier
                            .size(240.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(Color.White.copy(0.15f), Color.Transparent)
                                )
                            )
                    )
                    Image(
                        painter = painterResource(id = page.imageRes),
                        contentDescription = page.title,
                        modifier = Modifier.size(210.dp)
                    )
                }
            } else {
                // Emoji in glowing card
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .clip(RoundedCornerShape(36.dp))
                        .background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = page.emoji ?: "", fontSize = 68.sp)
                }
            }

            Text(
                page.title,
                color = Color.White,
                fontSize = if (page.imageRes != null) 42.sp else 30.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                letterSpacing = if (page.imageRes != null) 4.sp else 0.sp
            )
            Text(
                page.subtitle,
                color = Color.White.copy(0.88f),
                fontSize = 17.sp,
                textAlign = TextAlign.Center,
                lineHeight = 26.sp
            )
        }
    }
}
