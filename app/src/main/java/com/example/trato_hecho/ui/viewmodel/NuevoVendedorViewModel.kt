package com.example.trato_hecho.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.trato_hecho.data.model.VendedorEntity
import com.example.trato_hecho.data.repository.VendedorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NuevoVendedorState(
    val nombre: String = "",
    val nombreError: String? = null,
    val correo: String = "",
    val correoError: String? = null,
    val password: String = "",
    val passwordError: String? = null,
    val esEdicion: Boolean = false,
    val isFormValid: Boolean = false
)

class NuevoVendedorViewModel(
    private val repository: VendedorRepository
) : ViewModel() {

    private val _state = MutableStateFlow(NuevoVendedorState())
    val state: StateFlow<NuevoVendedorState> = _state.asStateFlow()

    fun cargarVendedor(correo: String) {
        if (correo.isBlank() || _state.value.esEdicion) return
        viewModelScope.launch {
            val vendedor = repository.obtenerVendedorPorCorreo(correo)
            if (vendedor != null) {
                _state.update {
                    it.copy(
                        nombre = vendedor.nombre,
                        correo = vendedor.correo,
                        password = vendedor.password,
                        esEdicion = true,
                        isFormValid = true
                    )
                }
            }
        }
    }

    fun onNombreChanged(nombre: String) {
        val error = if (nombre.isBlank()) "El nombre del vendedor es obligatorio" else null
        _state.update { it.copy(nombre = nombre, nombreError = error) }
        validarFormulario()
    }

    fun onCorreoChanged(correo: String) {
        val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        val error = when {
            correo.isBlank() -> "El correo es obligatorio"
            !correo.trim().matches(emailRegex) -> "Formato de correo inválido"
            else -> null
        }
        _state.update { it.copy(correo = correo, correoError = error) }
        validarFormulario()
    }

    fun onPasswordChanged(password: String) {
        val error = when {
            password.isBlank() -> "La contraseña es obligatoria"
            password.length < 4 -> "Debe tener al menos 4 caracteres"
            else -> null
        }
        _state.update { it.copy(password = password, passwordError = error) }
        validarFormulario()
    }

    private fun validarFormulario() {
        val current = _state.value
        val isValid = current.nombre.isNotBlank() && current.nombreError == null &&
                current.correo.isNotBlank() && current.correoError == null &&
                current.password.isNotBlank() && current.passwordError == null
        _state.update { it.copy(isFormValid = isValid) }
    }

    fun guardarVendedor(onSuccess: () -> Unit) {
        val current = _state.value
        if (!current.isFormValid) return

        viewModelScope.launch {
            val vendedor = VendedorEntity(
                correo = current.correo.trim().lowercase(),
                nombre = current.nombre.trim(),
                password = current.password
            )
            if (current.esEdicion) {
                repository.actualizarVendedor(vendedor)
            } else {
                repository.insertarVendedor(vendedor)
            }
            _state.value = NuevoVendedorState()
            onSuccess()
        }
    }
}

class NuevoVendedorViewModelFactory(
    private val repository: VendedorRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NuevoVendedorViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NuevoVendedorViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}