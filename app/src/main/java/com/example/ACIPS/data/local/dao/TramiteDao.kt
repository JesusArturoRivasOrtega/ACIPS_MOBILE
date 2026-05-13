package com.example.acips.data.local.dao

import androidx.room.*
import com.example.acips.data.local.entity.TramiteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TramiteDao {
    @Query("SELECT * FROM tramites ORDER BY fechaActualizacion DESC")
    fun getAllTramites(): Flow<List<TramiteEntity>>

    @Query("SELECT * FROM tramites WHERE id = :id")
    suspend fun getTramiteById(id: String): TramiteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(tramite: TramiteEntity)

    @Delete
    suspend fun delete(tramite: TramiteEntity)
}
