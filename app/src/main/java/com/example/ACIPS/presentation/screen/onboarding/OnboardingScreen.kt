package com.example.acips.presentation.screen.onboarding

import androidx.compose.animation.*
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.acips.core.constants.AppColors
import com.example.acips.core.constants.AppRoutes
import com.example.acips.presentation.component.AcipsPrimaryButton
import com.example.acips.presentation.component.AcipsTextButton
import kotlinx.coroutines.launch
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.acips.R

private data class OnboardingPage(
    val title: String,
    val subtitle: String,
    val emoji: String? = null,
    val imageRes: Int? = null,
    val isGradient: Boolean = false
)

private val pages = listOf(
    OnboardingPage(
        title = "ACIPS",
        subtitle = "Tu derecho, en tus manos",
        imageRes = R.drawable.logo,
        isGradient = true
    ),    OnboardingPage(
        "Conoce tus derechos",
        "Descubre todos los apoyos del gobierno a los que tienes derecho según tu perfil.",
        "📱"
    ),
    OnboardingPage(
        "Sin rechazos, sin filas de más",
        "Valida tus documentos con IA antes de salir de casa. Llega preparado, una sola vez.",
        "✅"
    )
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(onNavigate: (String) -> Unit) {
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            OnboardingPage(pages[page])
        }

        // Indicators + buttons overlay
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 20.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Dots
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(pages.size) { i ->
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(if (i == pagerState.currentPage) 24.dp else 8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (i == pagerState.currentPage) AppColors.Primary
                                else AppColors.BorderLight
                            )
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
private fun OnboardingPage(page: OnboardingPage) {
    if (page.isGradient) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(listOf(AppColors.Primary, AppColors.PrimaryLight))),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (page.imageRes != null) {

                    Image(
                        painter = painterResource(id = page.imageRes),
                        contentDescription = page.title,
                        modifier = Modifier.size(300.dp)
                    )

                } else {

                    Text(
                        text = page.emoji ?: "",
                        fontSize = 72.sp
                    )
                }
                Text(page.title, color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.Bold)
                Text(page.subtitle, color = Color.White.copy(0.9f), fontSize = 18.sp, textAlign = TextAlign.Center)
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.White)
                .padding(horizontal = 20.dp)
                .padding(top = 120.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            if (page.imageRes != null) {

                Image(
                    painter = painterResource(id = page.imageRes),
                    contentDescription = page.title,
                    modifier = Modifier.size(300.dp)
                )

            } else {

                Text(
                    text = page.emoji ?: "",
                    fontSize = 82.sp
                )
            }
            Text(page.title, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary, textAlign = TextAlign.Center)
            Text(
                page.subtitle,
                fontSize = 16.sp,
                color = AppColors.TextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }
    }
}
