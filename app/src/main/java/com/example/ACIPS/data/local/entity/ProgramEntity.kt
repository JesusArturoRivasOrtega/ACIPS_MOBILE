package com.example.acips.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "programs")
data class ProgramEntity(
    @PrimaryKey val id: String,
    val nombre: String,
    val institucion: String,
    val descripcion: String,
    val monto: Double?,
    val periodicidad: String,
    val categoria: String,
    val probability: Int = 0,
    val isEligible: Boolean = false
)
