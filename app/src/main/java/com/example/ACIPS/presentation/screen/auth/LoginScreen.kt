package com.example.acips.presentation.screen.auth

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.acips.core.constants.AppColors
import com.example.acips.core.constants.AppRoutes
import com.example.acips.presentation.component.AcipsPrimaryButton
import com.example.acips.presentation.component.AcipsTextButton
import com.example.acips.presentation.viewmodel.AuthState
import com.example.acips.presentation.viewmodel.AuthViewModel
import kotlinx.coroutines.delay

@Composable
fun LoginScreen(
    onNavigate: (String) -> Unit,
    vm: AuthViewModel = hiltViewModel()
) {
    var isLogin by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var showPasswordReset by remember { mutableStateOf(false) }
    var resetEmail by remember { mutableStateOf("") }
    var resetSent by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    val authState by vm.authState.collectAsState()
    val isLoading = authState is AuthState.Loading
    val errorMsg = (authState as? AuthState.Error)?.message

    val passwordMismatch = !isLogin && confirmPassword.isNotBlank() && password != confirmPassword

    LaunchedEffect(Unit) {
        delay(100)
        visible = true
    }

    LaunchedEffect(authState) {
        if (authState is AuthState.Success) {
            onNavigate(AppRoutes.HOME)
        }
    }

    val logoScale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.7f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "logoScale"
    )

    fun doAuth() {
        if (email.isBlank() || password.isBlank()) return
        focusManager.clearFocus()
        if (isLogin) {
            vm.login(email, password)
        } else {
            if (name.isBlank()) return
            if (password != confirmPassword) return
            vm.register(name, email = email, password = password)
        }
    }

    if (showPasswordReset) {
        PasswordResetDialog(
            email = resetEmail,
            onEmailChange = { resetEmail = it },
            sent = resetSent,
            onSend = { vm.sendPasswordReset(resetEmail, onSuccess = { resetSent = true }, onError = {}) },
            onDismiss = { showPasswordReset = false; resetSent = false; resetEmail = "" }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.42f)
                .background(Brush.linearGradient(listOf(AppColors.Primary, AppColors.PrimaryLight)))
        )

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(48.dp))

            AnimatedVisibility(visible = visible, enter = fadeIn() + scaleIn()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.scale(logoScale)
                ) {
                    Box(
                        modifier = Modifier.size(80.dp).clip(CircleShape).background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🛡️", fontSize = 36.sp)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("ACIPS", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                    Text("Tu derecho, en tus manos", color = Color.White.copy(0.9f), fontSize = 14.sp)
                }
            }

            Spacer(Modifier.height(32.dp))

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(400, 200)) + slideInVertically(tween(400, 200)) { 80 }
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(8.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.White)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Tab selector
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(AppColors.GrayLight),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            TabOption("Iniciar sesión", isLogin) {
                                isLogin = true
                                vm.resetState()
                            }
                            TabOption("Crear cuenta", !isLogin) {
                                isLogin = false
                                vm.resetState()
                            }
                        }

                        // ── Registro: nombre completo ────────────────────────────
                        AnimatedVisibility(
                            visible = !isLogin,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            AcipsField(
                                value = name, onValueChange = { name = it },
                                label = "Nombre completo",
                                icon = Icons.Filled.Person,
                                imeAction = ImeAction.Next,
                                onImeAction = { focusManager.moveFocus(FocusDirection.Down) }
                            )
                        }

                        // ── Correo ───────────────────────────────────────────────
                        AcipsField(
                            value = email, onValueChange = { email = it },
                            label = "Correo electrónico",
                            icon = Icons.Filled.Email,
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next,
                            onImeAction = { focusManager.moveFocus(FocusDirection.Down) }
                        )

                        // ── Contraseña ───────────────────────────────────────────
                        AcipsField(
                            value = password, onValueChange = { password = it },
                            label = "Contraseña",
                            icon = Icons.Filled.Lock,
                            keyboardType = KeyboardType.Password,
                            isPassword = true,
                            passwordVisible = passwordVisible,
                            onPasswordToggle = { passwordVisible = !passwordVisible },
                            imeAction = if (isLogin) ImeAction.Done else ImeAction.Next,
                            onImeAction = {
                                if (isLogin) doAuth()
                                else focusManager.moveFocus(FocusDirection.Down)
                            }
                        )

                        // ── Registro: repetir contraseña ─────────────────────────
                        AnimatedVisibility(
                            visible = !isLogin,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                AcipsField(
                                    value = confirmPassword, onValueChange = { confirmPassword = it },
                                    label = "Repetir contraseña",
                                    icon = Icons.Filled.LockOpen,
                                    keyboardType = KeyboardType.Password,
                                    isPassword = true,
                                    passwordVisible = confirmPasswordVisible,
                                    onPasswordToggle = { confirmPasswordVisible = !confirmPasswordVisible },
                                    imeAction = ImeAction.Done,
                                    onImeAction = { doAuth() },
                                    isError = passwordMismatch
                                )
                                AnimatedVisibility(visible = passwordMismatch) {
                                    Text(
                                        "Las contraseñas no coinciden",
                                        color = AppColors.Error,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(start = 4.dp)
                                    )
                                }
                            }
                        }

                        // ── Error message ────────────────────────────────────────
                        AnimatedVisibility(visible = errorMsg != null) {
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = AppColors.ErrorLight),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Filled.Error, null, tint = AppColors.Error, modifier = Modifier.size(16.dp))
                                    Text(errorMsg ?: "", color = AppColors.Error, fontSize = 13.sp)
                                }
                            }
                        }

                        // ── Botón principal ──────────────────────────────────────
                        val canSubmit = !isLoading &&
                                email.isNotBlank() && password.isNotBlank() &&
                                (isLogin || (name.isNotBlank() && confirmPassword.isNotBlank() && !passwordMismatch))

                        AcipsPrimaryButton(
                            text = when {
                                isLoading -> "Procesando..."
                                isLogin   -> "Iniciar sesión"
                                else      -> "Crear cuenta"
                            },
                            onClick = { doAuth() },
                            enabled = canSubmit
                        )

                        // ── ¿Olvidaste contraseña? (solo login) ──────────────────
                        if (isLogin) {
                            AcipsTextButton(
                                text = "¿Olvidaste tu contraseña?",
                                onClick = { resetEmail = email; showPasswordReset = true }
                            )
                        }

                        // ── Nota de privacidad ───────────────────────────────────
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Security, null, tint = AppColors.TextHint, modifier = Modifier.size(14.dp))
                            Text(
                                "Tus datos están cifrados y protegidos",
                                fontSize = 11.sp, color = AppColors.TextHint, textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun PasswordResetDialog(
    email: String,
    onEmailChange: (String) -> Unit,
    sent: Boolean,
    onSend: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Recuperar contraseña", fontWeight = FontWeight.Bold) },
        text = {
            if (sent) {
                Text("Te enviamos un correo a $email con instrucciones para restablecer tu contraseña.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Ingresa tu correo y te enviaremos un enlace para restablecer tu contraseña.")
                    OutlinedTextField(
                        value = email,
                        onValueChange = onEmailChange,
                        label = { Text("Correo electrónico") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppColors.Primary,
                            focusedLabelColor = AppColors.Primary
                        )
                    )
                }
            }
        },
        confirmButton = {
            if (sent) TextButton(onClick = onDismiss) { Text("Listo") }
            else TextButton(onClick = onSend, enabled = email.isNotBlank()) {
                Text("Enviar", color = AppColors.Primary)
            }
        },
        dismissButton = {
            if (!sent) TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
        shape = RoundedCornerShape(20.dp)
    )
}

@Composable
private fun RowScope.TabOption(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) AppColors.Primary else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
            color = if (isSelected) Color.White else AppColors.TextSecondary
        )
    }
}

@Composable
private fun AcipsField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: () -> Unit = {},
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onPasswordToggle: () -> Unit = {},
    isError: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, null, tint = if (isError) AppColors.Error else AppColors.Primary) },
        trailingIcon = if (isPassword) ({
            IconButton(onClick = onPasswordToggle) {
                Icon(
                    if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    null, tint = AppColors.TextSecondary
                )
            }
        }) else null,
        visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = KeyboardActions(onAny = { onImeAction() }),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        singleLine = true,
        isError = isError,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = if (isError) AppColors.Error else AppColors.Primary,
            focusedLabelColor = if (isError) AppColors.Error else AppColors.Primary,
            unfocusedBorderColor = if (isError) AppColors.Error else AppColors.BorderLight
        )
    )
}
