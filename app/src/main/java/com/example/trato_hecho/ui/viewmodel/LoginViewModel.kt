package com.example.trato_hecho.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.trato_hecho.data.local.SessionManager
import com.example.trato_hecho.data.repository.VendedorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginState(
    val identificador: String = "",
    val identificadorError: String? = null,
    val password: String = "",
    val passwordError: String? = null,
    val loginError: String? = null,
    val isLoading: Boolean = false,
    val isFormValid: Boolean = false
)

class LoginViewModel(
    private val vendedorRepository: VendedorRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            vendedorRepository.sincronizarVendedores()
        }
    }

    fun onIdentificadorChanged(valor: String) {
        val limpio = valor.trim()
        val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        val error = when {
            limpio.isBlank() -> "Ingrese usuario (admin) o correo de vendedor"
            limpio != "admin" && !limpio.matches(emailRegex) -> "Ingrese 'admin' o un correo válido"
            else -> null
        }
        _state.update {
            it.copy(
                identificador = valor,
                identificadorError = error,
                loginError = null
            )
        }
        validarFormulario()
    }

    fun onPasswordChanged(password: String) {
        val error = when {
            password.isBlank() -> "La contraseña es obligatoria"
            password.length < 4 -> "Debe tener al menos 4 caracteres"
            else -> null
        }
        _state.update {
            it.copy(
                password = password,
                passwordError = error,
                loginError = null
            )
        }
        validarFormulario()
    }

    private fun validarFormulario() {
        val current = _state.value
        val isValid = current.identificador.isNotBlank() && current.identificadorError == null &&
                current.password.isNotBlank() && current.passwordError == null
        _state.update { it.copy(isFormValid = isValid) }
    }

    fun iniciarSesion(onSuccess: () -> Unit) {
        val current = _state.value
        if (!current.isFormValid || current.isLoading) return

        val usuario = current.identificador.trim()
        val pass = current.password

        // 1. Validación exclusiva de Administrador (usuario: admin / pass: admin)
        if (usuario == "admin") {
            if (pass == "admin") {
                SessionManager.iniciarSesion(correo = "admin", rol = "Administrador")
                _state.value = LoginState()
                onSuccess()
            } else {
                _state.update { it.copy(loginError = "Contraseña de administrador incorrecta") }
            }
            return
        }

        // 2. Validación de Vendedor por correo registrado
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, loginError = null) }
            val vendedor = vendedorRepository.autenticarVendedor(usuario, pass)
            if (vendedor != null) {
                SessionManager.iniciarSesion(correo = vendedor.correo, rol = "Vendedor")
                _state.value = LoginState()
                onSuccess()
            } else {
                _state.update {
                    it.copy(
                        isLoading = false,
                        loginError = "Correo o contraseña de vendedor incorrectos"
                    )
                }
            }
        }
    }
}

class LoginViewModelFactory(
    private val vendedorRepository: VendedorRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LoginViewModel(vendedorRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}