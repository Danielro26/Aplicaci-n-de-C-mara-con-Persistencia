package com.example.aplicaciondecmaraconpersistencia.repository

import com.example.aplicaciondecmaraconpersistencia.model.Foto
import com.example.aplicaciondecmaraconpersistencia.model.FotoDao
import kotlinx.coroutines.flow.Flow

class FotoRepository(private val fotoDao: FotoDao) {
    val allFotos: Flow<List<Foto>> = fotoDao.getAllFotos()

    suspend fun insert(foto: Foto) {
        fotoDao.insert(foto)
    }
}

