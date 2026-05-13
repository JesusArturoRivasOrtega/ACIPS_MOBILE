package com.example.acips.presentation.screen.profile

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.acips.core.constants.AppColors
import com.example.acips.presentation.viewmodel.ProfileViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun ProfileScreen(
    vm: ProfileViewModel = hiltViewModel(),
    onLogout: () -> Unit = {}
) {
    val profile    by vm.profile.collectAsState()
    val elderMode  by vm.elderMode.collectAsState()
    val isLoading  by vm.isLoading.collectAsState()
    val firebaseUser = remember { FirebaseAuth.getInstance().currentUser }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val initials = remember(profile.nombre) {
        profile.nombre.trim().split(" ")
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .take(2).joinToString("").ifBlank { "?" }
    }

    val infinite = rememberInfiniteTransition(label = "profileAnim")
    // Rotating glow ring around avatar
    val ringRotation by infinite.animateFloat(0f, 360f,
        infiniteRepeatable(tween(6000, easing = LinearEasing)), "ringRot")
    // Subtle avatar pulse
    val avatarPulse by infinite.animateFloat(1f, 1.06f,
        infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse), "avPulse")

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Cerrar sesión", fontWeight = FontWeight.Bold) },
            text = { Text("¿Estás seguro de que quieres cerrar sesión?") },
            confirmButton = {
                TextButton(onClick = { showLogoutDialog = false; onLogout() }) {
                    Text("Sí, salir", color = AppColors.Error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Cancelar") }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .verticalScroll(rememberScrollState())
    ) {
        // ── Header ──────────────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                .background(
                    Brush.linearGradient(
                        listOf(AppColors.PrimaryDark, AppColors.Primary, Color(0xFF3D0F4F)),
                        start = Offset(0f, 0f),
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                    )
                )
                .padding(top = 40.dp, bottom = 48.dp),
            contentAlignment = Alignment.Center
        ) {
            // Decorative blobs
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = (-30).dp, y = 10.dp)
                    .size(130.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(listOf(Color.White.copy(0.08f), Color.Transparent))
                    )
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 20.dp, y = 20.dp)
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(listOf(AppColors.Gold.copy(0.15f), Color.Transparent))
                    )
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Avatar with rotating glow ring
                Box(contentAlignment = Alignment.Center) {
                    // Outer glow
                    Box(
                        modifier = Modifier
                            .size(108.dp)
                            .scale(avatarPulse)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(Color.White.copy(0.2f), Color.Transparent)
                                )
                            )
                    )
                    // Rotating sweep gradient ring
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .border(
                                width = 2.5.dp,
                                brush = Brush.sweepGradient(
                                    listOf(
                                        Color.Transparent,
                                        AppColors.Gold.copy(0.8f),
                                        Color.White.copy(0.9f),
                                        Color.Transparent
                                    )
                                ),
                                shape = CircleShape
                            )
                    )
                    // Avatar circle
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(AppColors.PrimaryDark, AppColors.TechPurple)
                                )
                            )
                            .border(3.dp, Color.White.copy(0.6f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Text(
                                initials,
                                color = Color.White,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                Text(
                    profile.nombre.ifBlank { "Cargando..." },
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                val emailToShow = profile.email.ifBlank { firebaseUser?.email ?: "" }
                if (emailToShow.isNotBlank()) {
                    Text(emailToShow, color = Color.White.copy(0.75f), fontSize = 13.sp)
                }

                // Active session badge
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(AppColors.Success)
                    )
                    Text(
                        "Sesión activa",
                        color = AppColors.Primary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── Cuenta ──────────────────────────────────────────────────────────────
        if (firebaseUser != null) {
            SectionHeader("Mi cuenta")
            ProfileCard {
                InfoRow(Icons.Outlined.Person, "Nombre completo",
                    profile.nombre.ifBlank { "—" })
                RowDivider()
                InfoRow(Icons.Outlined.Email, "Correo electrónico",
                    profile.email.ifBlank { firebaseUser.email ?: "—" })
                RowDivider()
                InfoRow(
                    Icons.Outlined.VerifiedUser, "Estado de cuenta",
                    if (firebaseUser.isEmailVerified) "Verificado ✓" else "Sin verificar"
                )
            }
            Spacer(Modifier.height(14.dp))
        }

        // ── Información personal ─────────────────────────────────────────────
        SectionHeader("Información personal")
        ProfileCard {
            InfoRow(Icons.Outlined.Cake, "Edad",
                if (profile.edad > 0) "${profile.edad} años" else "Sin registrar")
            RowDivider()
            InfoRow(Icons.Outlined.ChildCare, "Hijos",
                if (profile.numeroHijos > 0) "${profile.numeroHijos}" else "Sin registrar")
            RowDivider()
            InfoRow(Icons.Outlined.LocationCity, "Municipio",
                profile.municipio.ifBlank { "Sin registrar" })
            RowDivider()
            InfoRow(Icons.Outlined.Map, "Estado",
                profile.estado.ifBlank { "Sin registrar" })
            RowDivider()
            InfoRow(Icons.Outlined.Payments, "Pensión formal",
                if (profile.tienePensionFormal) "Sí" else "No")
        }
        Spacer(Modifier.height(14.dp))

        // ── Accesibilidad ────────────────────────────────────────────────────
        SectionHeader("Accesibilidad")
        ProfileCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AppColors.InfoLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Accessibility, null,
                            tint = AppColors.Info, modifier = Modifier.size(20.dp))
                    }
                    Column {
                        Text("Modo Adulto Mayor", fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold, color = AppColors.TextPrimary)
                        Text("Letras grandes y pantalla simplificada",
                            fontSize = 12.sp, color = AppColors.TextSecondary)
                    }
                }
                Switch(
                    checked = elderMode,
                    onCheckedChange = { vm.toggleElderMode() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = AppColors.White,
                        checkedTrackColor = AppColors.Primary
                    )
                )
            }
        }
        Spacer(Modifier.height(14.dp))

        // ── Privacidad ───────────────────────────────────────────────────────
        SectionHeader("Privacidad y datos")
        ProfileCard {
            ActionRow(Icons.Outlined.Shield, "Datos cifrados y protegidos") {}
            RowDivider()
            ActionRow(Icons.Outlined.DeleteForever, "Borrar mis datos",
                textColor = AppColors.Error) {}
        }
        Spacer(Modifier.height(14.dp))

        // ── Acerca de ────────────────────────────────────────────────────────
        SectionHeader("Acerca de ACIPS")
        ProfileCard {
            ActionRow(Icons.Outlined.Info, "Versión 1.0.0") {}
            RowDivider()
            ActionRow(Icons.Outlined.Email, "Contacto y soporte") {}
            RowDivider()
            ActionRow(Icons.Outlined.Gavel, "Términos y condiciones") {}
        }
        Spacer(Modifier.height(14.dp))

        // ── Cerrar sesión ────────────────────────────────────────────────────
        if (firebaseUser != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.ErrorLight),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showLogoutDialog = true }
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AppColors.Error.copy(0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Logout, null,
                            tint = AppColors.Error, modifier = Modifier.size(20.dp))
                    }
                    Text(
                        "Cerrar sesión",
                        fontSize = 15.sp, color = AppColors.Error,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.Filled.ChevronRight, null,
                        tint = AppColors.Error.copy(0.5f), modifier = Modifier.size(18.dp))
                }
            }
        }

        Spacer(Modifier.height(100.dp))
    }
}

// ── Private composables ───────────────────────────────────────────────────────

@Composable
private fun SectionHeader(text: String) {
    Text(
        text,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = AppColors.TextHint,
        letterSpacing = 0.5.sp,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 6.dp)
    )
}

@Composable
private fun ProfileCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(0.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.White)
    ) {
        Column(content = content)
    }
}

@Composable
private fun RowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = AppColors.BorderLight
    )
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(AppColors.PrimaryPale),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = AppColors.Primary, modifier = Modifier.size(18.dp))
        }
        Text(label, fontSize = 14.sp, color = AppColors.TextSecondary, modifier = Modifier.weight(1f))
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextPrimary)
    }
}

@Composable
private fun ActionRow(
    icon: ImageVector,
    label: String,
    textColor: Color = AppColors.TextPrimary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (textColor == AppColors.Error) AppColors.ErrorLight
                    else AppColors.PrimaryPale
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon, null,
                tint = if (textColor == AppColors.Error) AppColors.Error else AppColors.Primary,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(label, fontSize = 14.sp, color = textColor, modifier = Modifier.weight(1f))
        Icon(Icons.Filled.ChevronRight, null,
            tint = AppColors.BorderLight, modifier = Modifier.size(16.dp))
    }
}
