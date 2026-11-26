package com.example.trato_hecho.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.trato_hecho.data.model.ClienteEntity
import com.example.trato_hecho.data.repository.ClienteRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ListaClientesViewModel(private val repository: ClienteRepository) : ViewModel() {

    val clientes: StateFlow<List<ClienteEntity>> = repository.obtenerClientes()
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
            repository.sincronizarClientes()
        }
    }

    fun eliminarCliente(cliente: ClienteEntity) {
        viewModelScope.launch {
            repository.eliminarCliente(cliente)
        }
    }
}

class ListaClientesViewModelFactory(private val repository: ClienteRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ListaClientesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ListaClientesViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}