package com.example.acips.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "documents")
data class DocumentEntity(
    @PrimaryKey val id: String,
    val typeKey: String,
    val typeDisplayName: String,
    val status: String,
    val localPath: String? = null,
    val lastValidated: Long? = null,
    val expiryDate: String? = null,
    val notes: String? = null,
    val programId: String? = null
)
