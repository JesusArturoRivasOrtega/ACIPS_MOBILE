package com.example.acips.presentation.screen.map

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.acips.core.constants.AppColors
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

data class OfficeItem(
    val id: String,
    val nombre: String,
    val dependencia: String,
    val direccion: String,
    val telefono: String,
    val horario: String,
    val lat: Double,
    val lng: Double
)

private val demoOffices = listOf(
    OfficeItem("1", "Módulo Bienestar Xochimilco", "Secretaría de Bienestar",
        "Pino 36, Barrio San Juan, Xochimilco, CDMX", "800-900-2000", "Lun–Vie 9:00–17:00", 19.2565, -99.1041),
    OfficeItem("2", "Módulo Bienestar Iztapalapa", "Secretaría de Bienestar",
        "Av. Ermita Iztapalapa 2000, Iztapalapa, CDMX", "800-900-2000", "Lun–Vie 9:00–17:00", 19.3566, -99.0576),
    OfficeItem("3", "Unidad Médica IMSS-Bienestar Centro", "IMSS Bienestar",
        "Av. Chapultepec 1, Col. Centro, CDMX", "55-5627-6900", "Lun–Vie 7:00–19:00", 19.4267, -99.1556),
    OfficeItem("4", "Centro de Atención SEP — Becas", "SEP",
        "Argentina 28, Col. Centro Histórico, CDMX", "800-288-6688", "Lun–Vie 9:00–15:00", 19.4341, -99.1367),
    OfficeItem("5", "Oficina Jóvenes Construyendo el Futuro", "Secretaría del Trabajo",
        "Periférico Sur 4271, Fuentes del Pedregal, CDMX", "55-3000-2700", "Lun–Vie 9:00–16:00", 19.3050, -99.2031),
    OfficeItem("6", "Delegación SEDATU CDMX", "SEDATU",
        "Insurgentes Sur 1480, Barrio Actipan, Benito Juárez, CDMX", "55-5141-3600", "Lun–Vie 9:00–14:00", 19.3769, -99.1706)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfficesMapScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var selectedOffice by remember { mutableStateOf<OfficeItem?>(null) }
    var showMap by remember { mutableStateOf(true) }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val cdmxLatLng = LatLng(19.4326, -99.1332)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(cdmxLatLng, 11f)
    }

    // Animate camera to selected office
    LaunchedEffect(selectedOffice) {
        selectedOffice?.let { office ->
            cameraPositionState.animate(
                com.google.android.gms.maps.CameraUpdateFactory.newLatLngZoom(
                    LatLng(office.lat, office.lng), 15f
                ),
                durationMs = 800
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(AppColors.Background)) {
        // Header
        Box(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.linearGradient(listOf(AppColors.Primary, AppColors.PrimaryLight)))
                .padding(top = 8.dp, bottom = 16.dp)
        ) {
            Column {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = Color.White)
                }
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Oficinas cercanas", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("${demoOffices.size} módulos disponibles en CDMX",
                            color = Color.White.copy(0.85f), fontSize = 13.sp)
                    }
                    // Toggle map/list
                    IconButton(
                        onClick = { showMap = !showMap },
                        modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(Color.White.copy(0.2f))
                    ) {
                        Icon(
                            if (showMap) Icons.Filled.List else Icons.Filled.Map,
                            contentDescription = "Cambiar vista",
                            tint = Color.White
                        )
                    }
                }
            }
        }

        if (showMap) {
            // Google Map
            Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    uiSettings = MapUiSettings(zoomControlsEnabled = false, myLocationButtonEnabled = false)
                ) {
                    demoOffices.forEach { office ->
                        Marker(
                            state = MarkerState(LatLng(office.lat, office.lng)),
                            title = office.nombre,
                            snippet = office.horario,
                            onClick = {
                                selectedOffice = office
                                false
                            }
                        )
                    }
                }
                // Selected office overlay
                selectedOffice?.let { office ->
                    OfficeBottomCard(
                        office = office,
                        onClose = { selectedOffice = null },
                        onCall = { callPhone(context, office.telefono) },
                        onDirections = { openMaps(context, office.lat, office.lng, office.nombre) },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }

        // Office list (always shown or when list mode)
        if (!showMap || selectedOffice == null) {
            LazyColumn(
                modifier = if (showMap) Modifier.fillMaxWidth().height(200.dp)
                else Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(demoOffices) { i, office ->
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn(tween(250, i * 60)) + slideInHorizontally(tween(250, i * 60)) { -30 }
                    ) {
                        OfficeListCard(
                            office = office,
                            isSelected = selectedOffice?.id == office.id,
                            onClick = { selectedOffice = office },
                            onCall = { callPhone(context, office.telefono) },
                            onDirections = { openMaps(context, office.lat, office.lng, office.nombre) }
                        )
                    }
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
private fun OfficeBottomCard(
    office: OfficeItem,
    onClose: () -> Unit,
    onCall: () -> Unit,
    onDirections: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(8.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.White)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(office.nombre, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary, lineHeight = 18.sp)
                    Text(office.dependencia, fontSize = 12.sp, color = AppColors.TextSecondary)
                }
                IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = AppColors.TextSecondary, modifier = Modifier.size(18.dp))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.AccessTime, contentDescription = null, tint = AppColors.Success, modifier = Modifier.size(14.dp))
                Text(office.horario, fontSize = 12.sp, color = AppColors.TextSecondary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onCall,
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, AppColors.Primary)
                ) {
                    Icon(Icons.Filled.Phone, contentDescription = null, tint = AppColors.Primary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Llamar", fontSize = 13.sp, color = AppColors.Primary)
                }
                Button(
                    onClick = onDirections,
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary)
                ) {
                    Icon(Icons.Filled.Directions, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Cómo llegar", fontSize = 13.sp, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun OfficeListCard(
    office: OfficeItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    onCall: () -> Unit,
    onDirections: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(if (isSelected) 4.dp else 1.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) AppColors.PrimaryPale else AppColors.White),
        border = if (isSelected) BorderStroke(1.5.dp, AppColors.Primary) else null
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape)
                    .background(if (isSelected) AppColors.Primary else AppColors.PrimaryPale),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.LocationOn, contentDescription = null,
                    tint = if (isSelected) Color.White else AppColors.Primary, modifier = Modifier.size(24.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(office.nombre, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextPrimary, lineHeight = 18.sp)
                Text(office.dependencia, fontSize = 12.sp, color = AppColors.TextSecondary, modifier = Modifier.padding(top = 2.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)) {
                    Icon(Icons.Filled.AccessTime, contentDescription = null,
                        tint = AppColors.Success, modifier = Modifier.size(12.dp))
                    Text(office.horario, fontSize = 11.sp, color = AppColors.TextSecondary)
                }
                Row(modifier = Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onCall, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp)) {
                        Icon(Icons.Filled.Phone, contentDescription = null, tint = AppColors.Primary, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("Llamar", color = AppColors.Primary, fontSize = 12.sp)
                    }
                    TextButton(onClick = onDirections, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp)) {
                        Icon(Icons.Filled.Directions, contentDescription = null, tint = AppColors.Primary, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("Cómo llegar", color = AppColors.Primary, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

private fun callPhone(context: Context, phone: String) {
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
    context.startActivity(intent)
}

private fun openMaps(context: Context, lat: Double, lng: Double, name: String) {
    val uri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(name)})")
    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
        setPackage("com.google.android.apps.maps")
    }
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        val webUri = Uri.parse("https://maps.google.com/?q=$lat,$lng")
        context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
    }
}
