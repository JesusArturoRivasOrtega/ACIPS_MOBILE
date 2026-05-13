package com.example.acips.presentation.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.acips.core.constants.AppColors
import com.example.acips.core.constants.AppRoutes

enum class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(AppRoutes.HOME, "Inicio", Icons.Filled.Home, Icons.Outlined.Home),
    APOYOS(AppRoutes.RESULTS, "Mis Apoyos", Icons.Filled.CardGiftcard, Icons.Outlined.CardGiftcard),
    TRAMITES(AppRoutes.TRAMITES, "Trámites", Icons.Filled.Assignment, Icons.Outlined.Assignment),
    PROFILE(AppRoutes.PROFILE, "Perfil", Icons.Filled.Person, Icons.Outlined.Person)
}

@Composable
fun AcipsBottomNavBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    onScanClick: () -> Unit
) {
    // Glow pulse for central FAB
    val glowTransition = rememberInfiniteTransition(label = "fabGlow")
    val glowAlpha by glowTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glowAlpha"
    )
    val glowScale by glowTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.28f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glowScale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 12.dp)
            .background(AppColors.White)
            .padding(bottom = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavTab.entries.forEachIndexed { index, tab ->
                if (index == 2) {
                    // Central glowing scan FAB
                    Box(contentAlignment = Alignment.Center) {
                        // Outer glow ring
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .scale(glowScale)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            AppColors.Primary.copy(alpha = glowAlpha),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                        // FAB button
                        IconButton(
                            onClick = onScanClick,
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(AppColors.Primary, AppColors.PrimaryLight)
                                    )
                                )
                        ) {
                            Icon(
                                Icons.Filled.PhotoCamera,
                                contentDescription = "Escanear",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                val isSelected = currentRoute == tab.route || currentRoute?.startsWith(tab.route + "/") == true
                val iconColor by animateColorAsState(
                    targetValue = if (isSelected) AppColors.Primary else AppColors.TextSecondary,
                    animationSpec = tween(200),
                    label = "iconColor_${tab.name}"
                )
                val tabScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.1f else 1f,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "tabScale_${tab.name}"
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f).scale(tabScale)
                ) {
                    Box(contentAlignment = Alignment.TopCenter) {
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .offset(y = (-2).dp)
                                    .size(width = 24.dp, height = 3.dp)
                                    .clip(CircleShape)
                                    .background(AppColors.Primary)
                            )
                        }
                        IconButton(onClick = { onNavigate(tab.route) }) {
                            Icon(
                                if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = iconColor
                            )
                        }
                    }
                    Text(
                        tab.label,
                        fontSize = 10.sp,
                        color = iconColor
                    )
                }
            }
        }
    }
}
