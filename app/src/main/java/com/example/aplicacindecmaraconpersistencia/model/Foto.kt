package com.example.aplicaciondecmaraconpersistencia.model

import android.net.Uri
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters

@Entity(tableName = "fotos")
@TypeConverters(Converters::class)
data class Foto(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uri: Uri,
    val fechaHora: String,
    val latitud: Double,
    val longitud: Double
)
