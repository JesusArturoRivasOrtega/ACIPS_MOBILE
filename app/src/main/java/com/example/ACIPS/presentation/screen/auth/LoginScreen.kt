package com.example.acips.presentation.screen.auth

import androidx.compose.animation.*
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.ui.draw.alpha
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
    var isLogin          by remember { mutableStateOf(true) }
    var email            by remember { mutableStateOf("") }
    var password         by remember { mutableStateOf("") }
    var confirmPassword  by remember { mutableStateOf("") }
    var name             by remember { mutableStateOf("") }
    var passwordVisible  by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var showPasswordReset by remember { mutableStateOf(false) }
    var resetEmail       by remember { mutableStateOf("") }
    var resetSent        by remember { mutableStateOf(false) }
    var visible          by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    val authState by vm.authState.collectAsState()
    val isLoading = authState is AuthState.Loading
    val errorMsg  = (authState as? AuthState.Error)?.message
    val passwordMismatch = !isLogin && confirmPassword.isNotBlank() && password != confirmPassword

    LaunchedEffect(Unit) { delay(80); visible = true }
    LaunchedEffect(authState) {
        if (authState is AuthState.Success) onNavigate(AppRoutes.HOME)
    }

    val logoScale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.6f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "logoScale"
    )

    // Animated floating blobs
    val infinite = rememberInfiniteTransition(label = "loginBlobs")
    val blob1Y by infinite.animateFloat(-18f, 18f,
        infiniteRepeatable(tween(3000, easing = FastOutSlowInEasing), RepeatMode.Reverse), "lb1")
    val blob2Y by infinite.animateFloat(14f, -14f,
        infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse), "lb2")
    val blob3X by infinite.animateFloat(-10f, 10f,
        infiniteRepeatable(tween(3400, easing = FastOutSlowInEasing), RepeatMode.Reverse), "lb3")

    fun doAuth() {
        if (email.isBlank() || password.isBlank()) return
        focusManager.clearFocus()
        if (isLogin) vm.login(email, password)
        else {
            if (name.isBlank() || password != confirmPassword) return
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
        // Full gradient background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF3A0014), AppColors.Primary, AppColors.PrimaryLight)
                    )
                )
        )

        // Animated blobs in header area
        Box(
            modifier = Modifier
                .offset(x = (-50).dp, y = (blob1Y - 60).dp)
                .size(180.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(listOf(Color.White.copy(0.12f), Color.Transparent))
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 40.dp, y = (blob2Y + 20).dp)
                .size(140.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(listOf(AppColors.GoldLight.copy(0.18f), Color.Transparent))
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(x = blob3X.dp, y = 100.dp)
                .size(100.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(listOf(AppColors.TechPurple.copy(0.2f), Color.Transparent))
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(56.dp))

            // Logo section
            AnimatedVisibility(visible = visible, enter = fadeIn() + scaleIn()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.scale(logoScale)
                ) {
                    // Shield in glowing circle
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(88.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(Color.White.copy(0.25f), Color.Transparent)
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.18f))
                                .border(1.5.dp, Color.White.copy(0.3f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🛡️", fontSize = 32.sp)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "ACIPS",
                        color = Color.White,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 4.sp
                    )
                    Text(
                        "Tu derecho, en tus manos",
                        color = Color.White.copy(0.85f),
                        fontSize = 14.sp,
                        letterSpacing = 0.3.sp
                    )
                }
            }

            Spacer(Modifier.height(36.dp))

            // Glass card
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(400, 200)) + slideInVertically(tween(400, 200)) { 80 }
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(28.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.White)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Animated tab selector
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(AppColors.GrayLight)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                TabOption("Iniciar sesión", isLogin) {
                                    isLogin = true; vm.resetState()
                                }
                                TabOption("Crear cuenta", !isLogin) {
                                    isLogin = false; vm.resetState()
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = !isLogin,
                            enter = expandVertically(spring()) + fadeIn(),
                            exit = shrinkVertically(spring()) + fadeOut()
                        ) {
                            AcipsField(
                                value = name, onValueChange = { name = it },
                                label = "Nombre completo",
                                icon = Icons.Filled.Person,
                                imeAction = ImeAction.Next,
                                onImeAction = { focusManager.moveFocus(FocusDirection.Down) }
                            )
                        }

                        AcipsField(
                            value = email, onValueChange = { email = it },
                            label = "Correo electrónico",
                            icon = Icons.Filled.Email,
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next,
                            onImeAction = { focusManager.moveFocus(FocusDirection.Down) }
                        )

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
                                if (isLogin) doAuth() else focusManager.moveFocus(FocusDirection.Down)
                            }
                        )

                        AnimatedVisibility(
                            visible = !isLogin,
                            enter = expandVertically(spring()) + fadeIn(),
                            exit = shrinkVertically(spring()) + fadeOut()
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

                        AnimatedVisibility(visible = errorMsg != null) {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = AppColors.ErrorLight),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Error, null,
                                        tint = AppColors.Error, modifier = Modifier.size(16.dp))
                                    Text(errorMsg ?: "", color = AppColors.Error, fontSize = 13.sp)
                                }
                            }
                        }

                        val canSubmit = !isLoading && email.isNotBlank() && password.isNotBlank() &&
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

                        if (isLogin) {
                            AcipsTextButton(
                                text = "¿Olvidaste tu contraseña?",
                                onClick = { resetEmail = email; showPasswordReset = true }
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Security, null,
                                tint = AppColors.TextHint, modifier = Modifier.size(14.dp))
                            Text(
                                "Tus datos están cifrados y protegidos",
                                fontSize = 11.sp, color = AppColors.TextHint,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(48.dp))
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
                        value = email, onValueChange = onEmailChange,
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
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
private fun RowScope.TabOption(text: String, isSelected: Boolean, onClick: () -> Unit) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) AppColors.Primary else Color.Transparent,
        animationSpec = tween(250),
        label = "tabBg"
    )
    Box(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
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
        leadingIcon = {
            Icon(icon, null, tint = if (isError) AppColors.Error else AppColors.Primary)
        },
        trailingIcon = if (isPassword) ({
            IconButton(onClick = onPasswordToggle) {
                Icon(
                    if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    null, tint = AppColors.TextSecondary
                )
            }
        }) else null,
        visualTransformation = if (isPassword && !passwordVisible)
            PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = KeyboardActions(onAny = { onImeAction() }),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        singleLine = true,
        isError = isError,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = if (isError) AppColors.Error else AppColors.Primary,
            focusedLabelColor = if (isError) AppColors.Error else AppColors.Primary,
            unfocusedBorderColor = if (isError) AppColors.Error else AppColors.BorderLight
        )
    )
}
