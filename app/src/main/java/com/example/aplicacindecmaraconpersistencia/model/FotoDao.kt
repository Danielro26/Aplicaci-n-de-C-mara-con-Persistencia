package com.example.aplicaciondecmaraconpersistencia.model

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FotoDao {
    @Insert
    suspend fun insert(foto: Foto)

    @Query("SELECT * FROM fotos ORDER BY id DESC")
    fun getAllFotos(): Flow<List<Foto>>
}
