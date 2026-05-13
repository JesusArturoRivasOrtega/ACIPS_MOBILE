package com.example.acips.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.acips.data.local.dao.DocumentDao
import com.example.acips.data.local.dao.TramiteDao
import com.example.acips.data.local.entity.DocumentEntity
import com.example.acips.data.local.entity.ProgramEntity
import com.example.acips.data.local.entity.TramiteEntity

@Database(
    entities = [ProgramEntity::class, DocumentEntity::class, TramiteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun documentDao(): DocumentDao
    abstract fun tramiteDao(): TramiteDao
}
