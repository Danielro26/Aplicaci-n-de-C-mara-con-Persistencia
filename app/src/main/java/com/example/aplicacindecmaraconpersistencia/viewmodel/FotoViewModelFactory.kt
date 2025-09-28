package com.example.aplicaciondecmaraconpersistencia.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.aplicaciondecmaraconpersistencia.repository.FotoRepository

class FotoViewModelFactory(private val repository: FotoRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FotoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FotoViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
