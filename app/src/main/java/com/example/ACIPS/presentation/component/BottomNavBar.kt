package com.example.acips.presentation.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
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
    APOYOS(AppRoutes.RESULTS, "Apoyos", Icons.Filled.CardGiftcard, Icons.Outlined.CardGiftcard),
    TRAMITES(AppRoutes.TRAMITES, "Trámites", Icons.Filled.Assignment, Icons.Outlined.Assignment),
    PROFILE(AppRoutes.PROFILE, "Perfil", Icons.Filled.Person, Icons.Outlined.Person)
}

@Composable
fun AcipsBottomNavBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    onScanClick: () -> Unit
) {
    // Dual-wave pulsing glow for FAB
    val fabGlow = rememberInfiniteTransition(label = "fabGlow")

    val ring1Alpha by fabGlow.animateFloat(
        initialValue = 0.55f, targetValue = 0f,
        animationSpec = infiniteRepeatable(
            tween(1500, easing = FastOutSlowInEasing),
            RepeatMode.Restart
        ),
        label = "r1a"
    )
    val ring1Scale by fabGlow.animateFloat(
        initialValue = 1f, targetValue = 1.8f,
        animationSpec = infiniteRepeatable(
            tween(1500, easing = FastOutSlowInEasing),
            RepeatMode.Restart
        ),
        label = "r1s"
    )
    val ring2Alpha by fabGlow.animateFloat(
        initialValue = 0.4f, targetValue = 0f,
        animationSpec = infiniteRepeatable(
            tween(1500, delayMillis = 550, easing = FastOutSlowInEasing),
            RepeatMode.Restart
        ),
        label = "r2a"
    )
    val ring2Scale by fabGlow.animateFloat(
        initialValue = 1f, targetValue = 1.8f,
        animationSpec = infiniteRepeatable(
            tween(1500, delayMillis = 550, easing = FastOutSlowInEasing),
            RepeatMode.Restart
        ),
        label = "r2s"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 20.dp,
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                clip = false,
                ambientColor = AppColors.ShadowPrimary,
                spotColor = AppColors.ShadowPrimary
            )
            .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .background(AppColors.NavBarBg)
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(78.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavTab.entries.forEachIndexed { index, tab ->

                // Central glowing FAB at index == 2
                if (index == 2) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(74.dp)
                    ) {
                        // Ring 2 (outer)
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .scale(ring2Scale)
                                .clip(CircleShape)
                                .background(AppColors.Primary.copy(alpha = ring2Alpha))
                        )
                        // Ring 1 (inner)
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .scale(ring1Scale)
                                .clip(CircleShape)
                                .background(AppColors.Primary.copy(alpha = ring1Alpha))
                        )
                        // FAB button
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(AppColors.Primary, AppColors.TechPurple)
                                    )
                                )
                                .clickable { onScanClick() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.PhotoCamera,
                                contentDescription = "Escanear",
                                tint = Color.White,
                                modifier = Modifier.size(27.dp)
                            )
                        }
                    }
                }

                // Regular nav tab
                val isSelected = currentRoute == tab.route ||
                        currentRoute?.startsWith(tab.route + "/") == true
                val iconColor by animateColorAsState(
                    targetValue = if (isSelected) Color.White else AppColors.TextHint,
                    animationSpec = tween(250),
                    label = "ic_${tab.name}"
                )
                val tabScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.05f else 1f,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "ts_${tab.name}"
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .scale(tabScale)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (isSelected) Brush.linearGradient(
                                    listOf(AppColors.Primary, AppColors.PrimaryLight)
                                ) else Brush.linearGradient(
                                    listOf(Color.Transparent, Color.Transparent)
                                )
                            )
                            .clickable { onNavigate(tab.route) }
                            .padding(horizontal = 13.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = iconColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                tab.label,
                                fontSize = 9.sp,
                                color = iconColor,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }
}
