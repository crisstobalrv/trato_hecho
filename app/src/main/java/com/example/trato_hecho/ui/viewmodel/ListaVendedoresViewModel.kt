package com.example.trato_hecho.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.trato_hecho.data.model.VendedorEntity
import com.example.trato_hecho.data.repository.VendedorRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ListaVendedoresViewModel(
    private val repository: VendedorRepository
) : ViewModel() {

    val vendedores: StateFlow<List<VendedorEntity>> = repository.obtenerVendedores()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        sincronizar()
    }

    fun sincronizar() {
        viewModelScope.launch {
            repository.sincronizarVendedores()
        }
    }

    fun eliminarVendedor(vendedor: VendedorEntity) {
        viewModelScope.launch {
            repository.eliminarVendedor(vendedor)
        }
    }
}

class ListaVendedoresViewModelFactory(
    private val repository: VendedorRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ListaVendedoresViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ListaVendedoresViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}