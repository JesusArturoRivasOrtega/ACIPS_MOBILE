package com.example.acips.data.local.dao

import androidx.room.*
import com.example.acips.data.local.entity.DocumentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documents WHERE programId = :programId")
    fun getDocumentsByProgram(programId: String): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents")
    fun getAllDocuments(): Flow<List<DocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(document: DocumentEntity)

    @Delete
    suspend fun delete(document: DocumentEntity)

    @Query("UPDATE documents SET status = :status, lastValidated = :ts WHERE id = :id")
    suspend fun updateStatus(id: String, status: String, ts: Long)
}
