package com.example.acips.presentation.screen.chatbot

import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.acips.core.constants.AppColors
import com.example.acips.data.model.ChatMessage
import com.example.acips.presentation.viewmodel.ChatbotViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.launch

private val quickSuggestions = listOf(
    "A que apoyos tengo derecho",
    "Validar un documento",
    "Buscar oficina cercana",
    "Como tramitar Pension Bienestar"
)

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ChatbotScreen(
    onBack: () -> Unit,
    vm: ChatbotViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val audioPermission = rememberPermissionState(android.Manifest.permission.RECORD_AUDIO)

    var inputText by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else {
            null
        }
    }
    val speechIntent = remember {
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
    }

    DisposableEffect(speechRecognizer) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) = Unit
            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() = Unit
            override fun onEvent(eventType: Int, params: Bundle?) = Unit
            override fun onPartialResults(partialResults: Bundle?) {
                partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.let { inputText = it }
            }
            override fun onResults(results: Bundle?) {
                isListening = false
                val spokenText = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    .orEmpty()
                    .trim()
                if (spokenText.isNotBlank()) {
                    vm.sendMessage(spokenText)
                    inputText = ""
                }
            }
            override fun onError(error: Int) {
                isListening = false
            }
        })
        onDispose { speechRecognizer?.destroy() }
    }

    LaunchedEffect(state.messages.size, state.isLoading) {
        val lastIndex = state.messages.lastIndex.coerceAtLeast(0)
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
    ) {
        ChatHeader(onBack = onBack)

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp)
        ) {
            items(state.messages, key = { it.id }) { message ->
                ChatBubble(message)
            }
            if (state.isLoading) {
                item(key = "typing") { TypingIndicator() }
            }
        }

        if (state.messages.size <= 1) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(quickSuggestions) { suggestion ->
                    AssistChip(
                        onClick = { vm.sendMessage(suggestion) },
                        label = { Text(suggestion, fontSize = 13.sp) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = AppColors.PrimaryPale,
                            labelColor = AppColors.Primary
                        ),
                        border = BorderStroke(1.dp, AppColors.Primary.copy(alpha = 0.18f))
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = isListening,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppColors.Primary)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Filled.Mic, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Escuchando...", color = Color.White, fontSize = 14.sp)
            }
        }

        ChatInputBar(
            inputText = inputText,
            onInputChange = { inputText = it },
            isListening = isListening,
            canSend = inputText.isNotBlank(),
            onAction = {
                when {
                    inputText.isNotBlank() -> {
                        vm.sendMessage(inputText.trim())
                        inputText = ""
                        scope.launch {
                            if (state.messages.isNotEmpty()) {
                                listState.animateScrollToItem(state.messages.lastIndex)
                            }
                        }
                    }
                    isListening -> {
                        speechRecognizer?.stopListening()
                        isListening = false
                    }
                    audioPermission.status.isGranted && speechRecognizer != null -> {
                        isListening = true
                        speechRecognizer.startListening(speechIntent)
                    }
                    else -> audioPermission.launchPermissionRequest()
                }
            }
        )
    }
}

@Composable
private fun ChatHeader(onBack: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .background(Brush.linearGradient(listOf(AppColors.PrimaryDark, AppColors.Primary)))
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atras", tint = Color.White)
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.SmartToy, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Asistente ACIPS", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(AppColors.Success))
                    Text("En linea", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    val isUser = message.isUser
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(AppColors.PrimaryPale),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.SmartToy, contentDescription = null, tint = AppColors.Primary, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(8.dp))
        }
        Column(
            modifier = Modifier.widthIn(max = 292.dp),
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .clip(
                        RoundedCornerShape(
                            topStart = if (isUser) 18.dp else 6.dp,
                            topEnd = if (isUser) 6.dp else 18.dp,
                            bottomStart = 18.dp,
                            bottomEnd = 18.dp
                        )
                    )
                    .background(
                        when {
                            message.isError -> AppColors.ErrorLight
                            isUser -> AppColors.Primary
                            else -> AppColors.White
                        }
                    )
                    .border(
                        width = if (!isUser && !message.isError) 1.dp else 0.dp,
                        color = AppColors.BorderLight,
                        shape = RoundedCornerShape(18.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = message.text,
                    color = when {
                        message.isError -> AppColors.Error
                        isUser -> Color.White
                        else -> AppColors.TextPrimary
                    },
                    fontSize = 15.sp,
                    lineHeight = 21.sp
                )
            }
            Text(
                text = formatTime(message.timestamp),
                fontSize = 10.sp,
                color = AppColors.TextHint,
                modifier = Modifier.padding(top = 3.dp, start = 4.dp, end = 4.dp)
            )
        }
    }
}

@Composable
private fun TypingIndicator() {
    val dots = rememberInfiniteTransition(label = "typingDots")
    val scale1 by dots.animateFloat(0.75f, 1.15f, infiniteRepeatable(tween(420), RepeatMode.Reverse), label = "dot1")
    val scale2 by dots.animateFloat(0.75f, 1.15f, infiniteRepeatable(tween(420, delayMillis = 120), RepeatMode.Reverse), label = "dot2")
    val scale3 by dots.animateFloat(0.75f, 1.15f, infiniteRepeatable(tween(420, delayMillis = 240), RepeatMode.Reverse), label = "dot3")

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(AppColors.PrimaryPale),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.SmartToy, contentDescription = null, tint = AppColors.Primary, modifier = Modifier.size(18.dp))
        }
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp, 18.dp, 18.dp, 18.dp))
                .background(AppColors.White)
                .border(1.dp, AppColors.BorderLight, RoundedCornerShape(6.dp, 18.dp, 18.dp, 18.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(scale1, scale2, scale3).forEach { scale ->
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .scale(scale)
                        .clip(CircleShape)
                        .background(AppColors.Primary)
                )
            }
        }
    }
}

@Composable
private fun ChatInputBar(
    inputText: String,
    onInputChange: (String) -> Unit,
    isListening: Boolean,
    canSend: Boolean,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.White)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TextField(
            value = inputText,
            onValueChange = onInputChange,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp, max = 124.dp),
            placeholder = { Text("Escribe o habla...", color = AppColors.TextHint, fontSize = 14.sp) },
            maxLines = 4,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = AppColors.GrayLight,
                unfocusedContainerColor = AppColors.GrayLight,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = AppColors.Primary
            ),
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
            shape = RoundedCornerShape(24.dp)
        )

        IconButton(
            onClick = onAction,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(
                    when {
                        canSend -> AppColors.Primary
                        isListening -> AppColors.Error
                        else -> AppColors.BorderLight
                    }
                )
        ) {
            Icon(
                imageVector = when {
                    canSend -> Icons.AutoMirrored.Filled.Send
                    isListening -> Icons.Filled.Stop
                    else -> Icons.Filled.Mic
                },
                contentDescription = "Enviar o hablar",
                tint = if (canSend || isListening) Color.White else AppColors.TextSecondary
            )
        }
    }
}

private fun formatTime(timestamp: Long): String {
    val formatter = java.text.SimpleDateFormat("hh:mm a", java.util.Locale("es", "MX"))
    return formatter.format(java.util.Date(timestamp))
}
