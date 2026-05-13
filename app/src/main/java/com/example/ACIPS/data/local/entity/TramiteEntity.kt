package com.example.acips.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tramites")
data class TramiteEntity(
    @PrimaryKey val id: String,
    val programaId: String,
    val programaNombre: String,
    val estado: String,
    val folio: String,
    val dependencia: String,
    val fechaCreacion: Long,
    val fechaActualizacion: Long
)
