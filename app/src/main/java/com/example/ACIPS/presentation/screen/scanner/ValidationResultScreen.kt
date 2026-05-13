package com.example.acips.presentation.screen.scanner

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.acips.core.constants.AppColors
import com.example.acips.core.constants.AppRoutes
import com.example.acips.presentation.component.AcipsPrimaryButton
import com.example.acips.presentation.component.AcipsSecondaryButton
import com.example.acips.presentation.viewmodel.ScannerViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val LABEL_MAP = mapOf(
    "tipo_documento" to "Tipo de documento",
    "curp" to "CURP",
    "rfc" to "RFC",
    "nombre_completo" to "Nombre completo",
    "nombre_titular" to "Nombre del titular",
    "nombre_fiscal" to "Nombre fiscal",
    "clave_elector" to "Clave de elector",
    "vigencia" to "Vigencia",
    "sexo" to "Sexo",
    "fecha_detectada" to "Fecha detectada",
    "domicilio" to "Domicilio",
    "codigo_postal" to "Código postal",
    "emisor" to "Emisor",
    "folio" to "Folio",
    "municipio" to "Municipio",
    "entidad_nacimiento" to "Entidad de nacimiento",
    "regimen_fiscal" to "Régimen fiscal"
)

@Composable
fun ValidationResultScreen(onNavigate: (String) -> Unit, vm: ScannerViewModel = hiltViewModel()) {
    val state by vm.state.collectAsState()
    val result = state.result
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    if (result == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = AppColors.Primary)
        }
        return
    }

    val isValid = result.isValid
    val headerBg = if (isValid) AppColors.SuccessLight else AppColors.ErrorLight
    val iconBg = if (isValid) AppColors.Success else AppColors.Error
    val titleColor = if (isValid) AppColors.Success else AppColors.Error
    val title = if (isValid) "${result.documentType.displayName} — Válida" else "Documento con observaciones"

    var headerVisible by remember { mutableStateOf(false) }
    var checksVisible by remember { mutableStateOf(false) }
    var dataVisible by remember { mutableStateOf(false) }
    var actionsVisible by remember { mutableStateOf(false) }
    var dataExpanded by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        delay(80); headerVisible = true
        delay(300); checksVisible = true
        delay(200); dataVisible = true
        delay(150); actionsVisible = true
    }

    val iconScale by animateFloatAsState(
        targetValue = if (headerVisible) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "iconScale"
    )

    val extractedData = result.datosExtraidos.filter { (k, v) ->
        k != "tipo_documento" && v.toString().isNotBlank()
    }
    var editableData by remember(result) {
        mutableStateOf(
            buildMap {
                extractedData.forEach { (key, value) -> put(key, value.toString()) }
                result.missingFields.forEach { field -> putIfAbsent(field, "") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .verticalScroll(rememberScrollState())
    ) {
        AnimatedVisibility(
            visible = headerVisible,
            enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { -30 }
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().background(headerBg).padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier.size(72.dp).scale(iconScale).clip(CircleShape).background(iconBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (isValid) Icons.Filled.Check else Icons.Filled.Close,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = titleColor)
                    Text(
                        if (isValid) "Documento verificado correctamente" else (result.mainError ?: "Requiere revisión"),
                        fontSize = 14.sp,
                        color = if (isValid) AppColors.Success else AppColors.Error
                    )
                    if (result.tipoDetectado != null) {
                        Box(
                            modifier = Modifier.clip(RoundedCornerShape(999.dp))
                                .background(Color.White.copy(0.7f))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "Tipo detectado: ${result.tipoDetectado}",
                                fontSize = 12.sp, color = titleColor, fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (!isValid && result.suggestion != null) {
            AnimatedVisibility(
                visible = checksVisible,
                enter = fadeIn(tween(350)) + slideInHorizontally(tween(350)) { -40 }
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.White)
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.width(4.dp).fillMaxHeight().background(AppColors.Warning))
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("¿Qué puedo hacer?", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = AppColors.Warning)
                            Text(result.suggestion, fontSize = 13.sp, color = AppColors.TextSecondary, lineHeight = 19.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        // Datos extraídos
        if (extractedData.isNotEmpty()) {
            AnimatedVisibility(
                visible = dataVisible,
                enter = fadeIn(tween(350, 100)) + expandVertically(tween(350, 100))
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(2.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.White)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .clickable { dataExpanded = !dataExpanded }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Datos extraídos del documento",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AppColors.TextPrimary
                            )
                            Icon(
                                if (dataExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = AppColors.TextSecondary
                            )
                        }
                        AnimatedVisibility(visible = dataExpanded) {
                            Column {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = AppColors.BorderLight
                                )
                                editableData.entries.forEachIndexed { i, (key, value) ->
                                    Column(
                                        modifier = Modifier.fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            LABEL_MAP[key] ?: key.replace("_", " ").replaceFirstChar { it.uppercase() },
                                            fontSize = 13.sp,
                                            color = AppColors.TextSecondary,
                                        )
                                        OutlinedTextField(
                                            value = value,
                                            onValueChange = { newValue ->
                                                editableData = editableData.toMutableMap().apply {
                                                    put(key, newValue)
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = key !in setOf("domicilio"),
                                            textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = AppColors.Primary,
                                                unfocusedBorderColor = AppColors.BorderLight,
                                                focusedLabelColor = AppColors.Primary,
                                                cursorColor = AppColors.Primary
                                            )
                                        )
                                    }
                                    if (i < editableData.size - 1) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                            color = AppColors.BorderLight
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        // Verificaciones
        Text(
            "Verificaciones",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = AppColors.TextSecondary,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(2.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.White)
        ) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                result.checks.forEachIndexed { i, check ->
                    AnimatedVisibility(
                        visible = checksVisible,
                        enter = fadeIn(tween(300, i * 80)) + slideInHorizontally(tween(300, i * 80)) { if (check.passed) -30 else 30 }
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                val dotScale by animateFloatAsState(
                                    targetValue = if (checksVisible) 1f else 0f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    ),
                                    label = "dotScale$i"
                                )
                                Box(
                                    modifier = Modifier.size(28.dp).scale(dotScale).clip(CircleShape)
                                        .background(if (check.passed) AppColors.SuccessLight else AppColors.ErrorLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        if (check.passed) Icons.Filled.Check else Icons.Filled.Close,
                                        contentDescription = null,
                                        tint = if (check.passed) AppColors.Success else AppColors.Error,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(check.label, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = AppColors.TextPrimary)
                                    Text(check.message, fontSize = 12.sp, color = AppColors.TextSecondary)
                                }
                            }
                            if (i < result.checks.size - 1) {
                                HorizontalDivider(color = AppColors.BorderLight, modifier = Modifier.padding(horizontal = 16.dp))
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        AnimatedVisibility(
            visible = actionsVisible,
            enter = fadeIn(tween(350)) + slideInVertically(tween(350)) { 40 }
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                saveError?.let { message ->
                    Text(message, color = AppColors.Error, fontSize = 13.sp, lineHeight = 18.sp)
                }
                AcipsPrimaryButton(
                    text = if (isSaving) "Guardando..." else "Guardar documento verificado",
                    enabled = !isSaving,
                    onClick = {
                        scope.launch {
                            isSaving = true
                            saveError = null
                            try {
                                vm.confirmVerifiedDocument(
                                    context = context,
                                    correctedData = editableData
                                )
                                onNavigate(AppRoutes.WALLET)
                            } catch (exc: Exception) {
                                saveError = exc.message ?: "No se pudo guardar el documento."
                            } finally {
                                isSaving = false
                            }
                        }
                    }
                )
                AcipsSecondaryButton(
                    text = "Volver a escanear",
                    onClick = { vm.reset(); onNavigate(AppRoutes.SCANNER) }
                )
                if (!isValid) {
                    TextButton(onClick = { onNavigate(AppRoutes.CHATBOT) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Necesito ayuda", color = AppColors.Primary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        Spacer(Modifier.height(40.dp))
    }
}
