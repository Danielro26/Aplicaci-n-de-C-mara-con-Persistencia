package com.example.aplicaciondecmaraconpersistencia.viewmodel

import androidx.lifecycle.*
import com.example.aplicaciondecmaraconpersistencia.model.Foto
import com.example.aplicaciondecmaraconpersistencia.repository.FotoRepository
import kotlinx.coroutines.launch

class FotoViewModel(private val repository: FotoRepository) : ViewModel() {
    val allFotos: LiveData<List<Foto>> = repository.allFotos.asLiveData()

    fun guardarFoto(foto: Foto) = viewModelScope.launch {
        repository.insert(foto)
    }
}


