package com.example.acips.presentation.screen.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
    val profile by vm.profile.collectAsState()
    val elderMode by vm.elderMode.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val firebaseUser = remember { FirebaseAuth.getInstance().currentUser }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val initials = remember(profile.nombre) {
        profile.nombre
            .trim()
            .split(" ")
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .take(2)
            .joinToString("")
            .ifBlank { "?" }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Cerrar sesión", fontWeight = FontWeight.Bold) },
            text = { Text("¿Estás seguro de que quieres cerrar sesión?") },
            confirmButton = {
                TextButton(onClick = { showLogoutDialog = false; onLogout() }) {
                    Text("Sí, salir", color = AppColors.Error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Cancelar") }
            },
            shape = RoundedCornerShape(20.dp)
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
                .background(Brush.linearGradient(listOf(AppColors.Primary, AppColors.PrimaryLight)))
                .padding(top = 36.dp, bottom = 44.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Avatar con iniciales
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(AppColors.PrimaryDark)
                        .border(3.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(initials, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Nombre
                Text(
                    text = profile.nombre.ifBlank { "Cargando..." },
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                // Email
                val emailToShow = profile.email.ifBlank { firebaseUser?.email ?: "" }
                if (emailToShow.isNotBlank()) {
                    Text(emailToShow, color = Color.White.copy(0.85f), fontSize = 13.sp)
                }

                // Badge de sesión
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White)
                        .padding(horizontal = 14.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "Sesión activa",
                        color = AppColors.Primary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── Cuenta ──────────────────────────────────────────────────────────────
        if (firebaseUser != null) {
            SectionTitle("Mi cuenta")
            InfoCard {
                InfoRow(Icons.Outlined.Person, "Nombre completo",
                    profile.nombre.ifBlank { "—" })
                RowDivider()
                InfoRow(Icons.Outlined.Email, "Correo electrónico",
                    (profile.email.ifBlank { firebaseUser.email }) ?: "—")
                RowDivider()
                InfoRow(
                    Icons.Outlined.VerifiedUser, "Estado de cuenta",
                    if (firebaseUser.isEmailVerified) "Verificado ✓" else "Sin verificar"
                )
            }
            Spacer(Modifier.height(12.dp))
        }

        // ── Datos personales ────────────────────────────────────────────────────
        SectionTitle("Información personal")
        InfoCard {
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
        Spacer(Modifier.height(12.dp))

        // ── Accesibilidad ───────────────────────────────────────────────────────
        SectionTitle("Accesibilidad")
        InfoCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Modo Adulto Mayor", fontSize = 15.sp,
                        fontWeight = FontWeight.Medium, color = AppColors.TextPrimary)
                    Text("Letras grandes y pantalla simplificada",
                        fontSize = 12.sp, color = AppColors.TextSecondary)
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
        Spacer(Modifier.height(12.dp))

        // ── Privacidad ──────────────────────────────────────────────────────────
        SectionTitle("Privacidad y datos")
        InfoCard {
            ActionRow(Icons.Outlined.Shield, "Datos cifrados y protegidos") {}
            RowDivider()
            ActionRow(Icons.Outlined.DeleteForever, "Borrar mis datos",
                textColor = AppColors.Error) {}
        }
        Spacer(Modifier.height(12.dp))

        // ── Acerca de ───────────────────────────────────────────────────────────
        SectionTitle("Acerca de ACIPS")
        InfoCard {
            ActionRow(Icons.Outlined.Info, "Versión 1.0.0") {}
            RowDivider()
            ActionRow(Icons.Outlined.Email, "Contacto y soporte") {}
            RowDivider()
            ActionRow(Icons.Outlined.Gavel, "Términos y condiciones") {}
        }
        Spacer(Modifier.height(12.dp))

        // ── Cerrar sesión ───────────────────────────────────────────────────────
        if (firebaseUser != null) {
            AnimatedVisibility(visible = true, enter = fadeIn(), exit = fadeOut()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(1.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.ErrorLight)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showLogoutDialog = true }
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Filled.Logout, null,
                            tint = AppColors.Error, modifier = Modifier.size(20.dp))
                        Text("Cerrar sesión", fontSize = 15.sp,
                            color = AppColors.Error, fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f))
                        Icon(Icons.Filled.ChevronRight, null,
                            tint = AppColors.Error, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(100.dp))
    }
}

// ── Composables privados ──────────────────────────────────────────────────────

@Composable
private fun SectionTitle(text: String) {
    Text(
        text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextSecondary,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 4.dp)
    )
}

@Composable
private fun InfoCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(1.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.White)
    ) {
        Column(content = content)
    }
}

@Composable
private fun RowDivider() {
    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = AppColors.BorderLight)
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, null, tint = AppColors.Primary, modifier = Modifier.size(20.dp))
        Text(label, fontSize = 14.sp, color = AppColors.TextSecondary, modifier = Modifier.weight(1f))
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = AppColors.TextPrimary)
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
        Icon(icon, null,
            tint = if (textColor == AppColors.Error) AppColors.Error else AppColors.Primary,
            modifier = Modifier.size(20.dp))
        Text(label, fontSize = 14.sp, color = textColor, modifier = Modifier.weight(1f))
        Icon(Icons.Filled.ChevronRight, null, tint = AppColors.TextHint, modifier = Modifier.size(16.dp))
    }
}
