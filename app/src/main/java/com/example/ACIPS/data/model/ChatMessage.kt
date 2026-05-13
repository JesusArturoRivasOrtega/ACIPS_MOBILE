package com.example.acips.data.model

data class ChatMessage(
    val id: String,
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val imagePath: String? = null,
    val isError: Boolean = false,
    val isLoading: Boolean = false
)
