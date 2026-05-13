package com.example.acips.presentation.screen.scanner

import android.net.Uri
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraControl
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.acips.core.constants.AppColors
import com.example.acips.core.constants.AppRoutes
import com.example.acips.data.model.DocumentType
import com.example.acips.presentation.viewmodel.ScannerPhase
import com.example.acips.presentation.viewmodel.ScannerViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import java.io.File
import java.util.concurrent.Executors

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ScannerScreen(
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
    vm: ScannerViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraPermission = rememberPermissionState(android.Manifest.permission.CAMERA)

    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var cameraControl by remember { mutableStateOf<CameraControl?>(null) }
    var torchEnabled by remember { mutableStateOf(false) }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }

    val isProcessing = state.phase in setOf(
        ScannerPhase.CORRECTING,
        ScannerPhase.EXTRACTING,
        ScannerPhase.VALIDATING
    )

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { vm.processImage(it, context) }
    }

    LaunchedEffect(state.phase) {
        if (state.phase == ScannerPhase.DONE) {
            onNavigate(AppRoutes.VALIDATION)
        }
    }

    LaunchedEffect(torchEnabled) {
        cameraControl?.enableTorch(torchEnabled)
    }

    DisposableEffect(Unit) {
        onDispose {
            cameraControl?.enableTorch(false)
            analysisExecutor.shutdown()
            runCatching { ProcessCameraProvider.getInstance(context).get().unbindAll() }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF101214))
    ) {
        ScannerHeader(
            documentName = state.documentType.displayName,
            torchEnabled = torchEnabled,
            onBack = onBack,
            onToggleTorch = { torchEnabled = !torchEnabled }
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            if (cameraPermission.status.isGranted) {
                CameraPreview(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(18.dp)),
                    onImageCaptureReady = { imageCapture = it },
                    onCameraControlReady = { cameraControl = it },
                    onFrameQuality = vm::updateQuality,
                    analysisExecutor = analysisExecutor
                )
            } else {
                PermissionPanel(onRequestPermission = { cameraPermission.launchPermissionRequest() })
            }

            ScannerFrame(
                visible = !isProcessing,
                aspectRatio = state.documentType.scanAspectRatio,
                hint = state.documentType.captureHint,
                isTooDark = state.quality.isTooDark,
                onEnableTorch = { torchEnabled = true }
            )
        }

        QualityRow(isProcessing = isProcessing, quality = state.quality)

        AnimatedVisibility(visible = isProcessing, enter = fadeIn(), exit = fadeOut()) {
            ProcessingPanel(phase = state.phase, progress = state.progress)
        }

        AnimatedVisibility(visible = state.phase == ScannerPhase.ERROR, enter = fadeIn(), exit = fadeOut()) {
            ErrorPanel(message = state.error ?: "No se pudo procesar el documento.", onRetry = vm::reset)
        }

        BottomControls(
            isProcessing = isProcessing,
            onGallery = { galleryLauncher.launch("image/*") },
            onCapture = {
                if (!cameraPermission.status.isGranted) {
                    cameraPermission.launchPermissionRequest()
                    return@BottomControls
                }
                val capture = imageCapture
                if (capture == null) {
                    galleryLauncher.launch("image/*")
                    return@BottomControls
                }
                val outputFile = File(context.cacheDir, "scan_${System.currentTimeMillis()}.jpg")
                val options = ImageCapture.OutputFileOptions.Builder(outputFile).build()
                capture.takePicture(
                    options,
                    ContextCompat.getMainExecutor(context),
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                            vm.processImage(Uri.fromFile(outputFile), context)
                        }

                        override fun onError(exception: ImageCaptureException) {
                            vm.reset()
                        }
                    }
                )
            },
            onChangeType = {
                val types = DocumentType.entries
                val nextIndex = (types.indexOf(state.documentType) + 1) % types.size
                vm.setDocumentType(types[nextIndex])
            }
        )
    }
}

@Composable
private fun ScannerHeader(
    documentName: String,
    torchEnabled: Boolean,
    onBack: () -> Unit,
    onToggleTorch: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atras", tint = Color.White)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
            Text("Escanear documento", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Text(documentName, color = AppColors.GoldLight, fontSize = 13.sp, textAlign = TextAlign.Center)
        }
        IconButton(onClick = onToggleTorch) {
            Icon(
                imageVector = if (torchEnabled) Icons.Filled.FlashlightOn else Icons.Filled.FlashlightOff,
                contentDescription = "Linterna",
                tint = if (torchEnabled) AppColors.GoldLight else Color.White.copy(alpha = 0.65f)
            )
        }
    }
}

@Composable
private fun CameraPreview(
    modifier: Modifier,
    onImageCaptureReady: (ImageCapture) -> Unit,
    onCameraControlReady: (CameraControl) -> Unit,
    onFrameQuality: (Int, Double) -> Unit,
    analysisExecutor: java.util.concurrent.Executor
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    AndroidView(
        modifier = modifier.background(Color.Black),
        factory = { ctx ->
            PreviewView(ctx).apply {
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                scaleType = PreviewView.ScaleType.FILL_CENTER
                val providerFuture = ProcessCameraProvider.getInstance(ctx)
                providerFuture.addListener({
                    val provider = providerFuture.get()
                    val preview = Preview.Builder()
                        .setTargetResolution(Size(1280, 960))
                        .build()
                        .also { it.surfaceProvider = surfaceProvider }
                    val capture = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                        .setJpegQuality(92)
                        .setTargetResolution(Size(1920, 1440))
                        .build()
                    val analyzer = ImageAnalysis.Builder()
                        .setTargetResolution(Size(640, 480))
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                        .also {
                            var frameCount = 0
                            it.setAnalyzer(analysisExecutor) { proxy ->
                                frameCount += 1
                                if (frameCount % 20 == 0) {
                                    val buffer = proxy.planes[0].buffer
                                    val bytes = ByteArray(buffer.remaining())
                                    buffer.get(bytes)
                                    onFrameQuality(calcBrightness(bytes), calcBlurVariance(bytes))
                                }
                                proxy.close()
                            }
                        }
                    provider.unbindAll()
                    val camera = provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        capture,
                        analyzer
                    )
                    onImageCaptureReady(capture)
                    onCameraControlReady(camera.cameraControl)
                }, ContextCompat.getMainExecutor(context))
            }
        }
    )
}

@Composable
private fun PermissionPanel(onRequestPermission: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.42f)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF1C2024))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = Color.White.copy(alpha = 0.55f), modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(12.dp))
        Text("Necesitamos permiso de camara para escanear.", color = Color.White.copy(alpha = 0.82f), textAlign = TextAlign.Center)
        Spacer(Modifier.height(14.dp))
        Button(onClick = onRequestPermission, colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary)) {
            Text("Conceder permiso")
        }
    }
}

@Composable
private fun ScannerFrame(
    visible: Boolean,
    aspectRatio: Float,
    hint: String,
    isTooDark: Boolean,
    onEnableTorch: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "scannerLine")
    val lineProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse),
        label = "lineProgress"
    )

    val frameModifier = if (aspectRatio >= 1f) {
        Modifier.fillMaxWidth(0.92f).aspectRatio(aspectRatio)
    } else {
        Modifier.fillMaxHeight(0.86f).aspectRatio(aspectRatio)
    }

    Box(modifier = frameModifier.padding(4.dp)) {
        val corner = AppColors.GoldLight
        val cornerSize = 34.dp
        val cornerWidth = 4.dp
        Box(Modifier.align(Alignment.TopStart).size(cornerSize, cornerWidth).background(corner))
        Box(Modifier.align(Alignment.TopStart).size(cornerWidth, cornerSize).background(corner))
        Box(Modifier.align(Alignment.TopEnd).size(cornerSize, cornerWidth).background(corner))
        Box(Modifier.align(Alignment.TopEnd).size(cornerWidth, cornerSize).background(corner))
        Box(Modifier.align(Alignment.BottomStart).size(cornerSize, cornerWidth).background(corner))
        Box(Modifier.align(Alignment.BottomStart).size(cornerWidth, cornerSize).background(corner))
        Box(Modifier.align(Alignment.BottomEnd).size(cornerSize, cornerWidth).background(corner))
        Box(Modifier.align(Alignment.BottomEnd).size(cornerWidth, cornerSize).background(corner))

        if (visible) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val y = lineProgress * size.height
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, AppColors.GoldLight, Color.White, AppColors.GoldLight, Color.Transparent)
                    ),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 3f
                )
            }
        }

        if (isTooDark) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xD9000000))
                    .clickable(onClick = onEnableTorch)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Filled.FlashlightOn, contentDescription = null, tint = AppColors.GoldLight, modifier = Modifier.size(16.dp))
                Text("Poca luz, toca para activar linterna", color = Color.White, fontSize = 12.sp)
            }
        }

        Text(
            hint,
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 13.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color.Black.copy(alpha = 0.42f))
                .padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun QualityRow(
    isProcessing: Boolean,
    quality: com.example.acips.presentation.viewmodel.ImageQuality
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        QualityChip("Encuadre", Icons.Filled.CropFree, quality.encuadreOk || isProcessing, Modifier.weight(1f))
        QualityChip("Luz", Icons.Filled.WbSunny, quality.iluminacionOk || isProcessing, Modifier.weight(1f))
        QualityChip(
            "Enfoque",
            if (quality.enfoqueOk) Icons.Filled.CenterFocusStrong else Icons.Filled.BlurOn,
            quality.enfoqueOk || isProcessing,
            Modifier.weight(1f)
        )
    }
}

@Composable
private fun QualityChip(label: String, icon: ImageVector, ok: Boolean, modifier: Modifier = Modifier) {
    val bg = if (ok) AppColors.SuccessLight else AppColors.WarningLight
    val fg = if (ok) AppColors.Success else AppColors.Warning
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, color = fg, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ProcessingPanel(phase: ScannerPhase, progress: Float) {
    val label = when (phase) {
        ScannerPhase.CORRECTING -> "Preparando imagen..."
        ScannerPhase.EXTRACTING -> "Leyendo texto del documento..."
        ScannerPhase.VALIDATING -> "Validando campos..."
        else -> "Procesando..."
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = Color.White, fontSize = 14.sp)
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = AppColors.GoldLight,
            trackColor = Color.White.copy(alpha = 0.18f)
        )
    }
}

@Composable
private fun ErrorPanel(message: String, onRetry: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp),
        shape = RoundedCornerShape(14.dp),
        color = AppColors.ErrorLight
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = AppColors.Error)
                Text(message, color = AppColors.Error, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.weight(1f))
            }
            TextButton(onClick = onRetry, modifier = Modifier.align(Alignment.End)) {
                Icon(Icons.Filled.Refresh, contentDescription = null, tint = AppColors.Primary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Intentar de nuevo", color = AppColors.Primary)
            }
        }
    }
}

@Composable
private fun BottomControls(
    isProcessing: Boolean,
    onGallery: () -> Unit,
    onCapture: () -> Unit,
    onChangeType: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 28.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        RoundToolButton(Icons.Filled.Image, "Galeria", enabled = !isProcessing, onClick = onGallery)
        Box(
            modifier = Modifier
                .size(78.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(4.dp, AppColors.GoldLight, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            IconButton(onClick = onCapture, enabled = !isProcessing, modifier = Modifier.size(70.dp)) {
                if (isProcessing) {
                    CircularProgressIndicator(color = AppColors.Primary, strokeWidth = 3.dp, modifier = Modifier.size(30.dp))
                } else {
                    Icon(Icons.Filled.PhotoCamera, contentDescription = "Capturar", tint = AppColors.Primary, modifier = Modifier.size(34.dp))
                }
            }
        }
        RoundToolButton(Icons.Filled.SwapHoriz, "Cambiar", enabled = !isProcessing, onClick = onChangeType)
    }
}

@Composable
private fun RoundToolButton(icon: ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        IconButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = if (enabled) 0.14f else 0.06f))
        ) {
            Icon(icon, contentDescription = label, tint = Color.White.copy(alpha = if (enabled) 0.95f else 0.35f))
        }
        Text(label, color = Color.White.copy(alpha = 0.78f), fontSize = 11.sp)
    }
}

private fun calcBrightness(bytes: ByteArray): Int {
    if (bytes.isEmpty()) return 128
    var sum = 0L
    var count = 0
    for (index in bytes.indices step 16) {
        sum += bytes[index].toInt() and 0xFF
        count += 1
    }
    return if (count == 0) 128 else (sum / count).toInt()
}

private fun calcBlurVariance(bytes: ByteArray): Double {
    if (bytes.size < 100) return 1000.0
    val sampled = bytes.indices.step(8).map { bytes[it].toInt() and 0xFF }
    val mean = sampled.average()
    return sampled.map { value -> (value - mean) * (value - mean) }.average()
}
