package com.example.trato_hecho

import com.example.trato_hecho.data.local.SessionManager
import com.example.trato_hecho.data.model.VendedorEntity
import com.example.trato_hecho.data.repository.VendedorRepository
import com.example.trato_hecho.ui.viewmodel.LoginViewModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var vendedorRepository: VendedorRepository
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setup() {
        SessionManager.cerrarSesion()
        vendedorRepository = mockk(relaxed = true)
        viewModel = LoginViewModel(vendedorRepository)
    }

    @Test
    fun `identificador que no es admin ni correo valido marca error`() {
        viewModel.onIdentificadorChanged("usuario_cualquiera")
        viewModel.onPasswordChanged("1234")

        val state = viewModel.state.value
        assertEquals("Ingrese 'admin' o un correo válido", state.identificadorError)
        assertFalse(state.isFormValid)
    }

    @Test
    fun `admin con password incorrecta rechaza el ingreso`() {
        var ingresoExitoso = false
        viewModel.onIdentificadorChanged("admin")
        viewModel.onPasswordChanged("clave_mala")

        viewModel.iniciarSesion { ingresoExitoso = true }

        assertFalse(ingresoExitoso)
        assertEquals("Contraseña de administrador incorrecta", viewModel.state.value.loginError)
    }

    @Test
    fun `admin con credenciales correctas inicia sesion como Administrador`() {
        var ingresoExitoso = false
        viewModel.onIdentificadorChanged("admin")
        viewModel.onPasswordChanged("admin")

        viewModel.iniciarSesion { ingresoExitoso = true }

        assertTrue(ingresoExitoso)
        assertEquals("admin", SessionManager.usuarioCorreo.value)
        assertEquals("Administrador", SessionManager.rolActivo.value)
    }

    @Test
    fun `vendedor registrado inicia sesion con su correo y rol Vendedor`() = runTest {
        val vendedor = VendedorEntity(
            correo = "vendedor@tratohecho.cl",
            nombre = "Carlos Soto",
            password = "pass123"
        )
        coEvery { vendedorRepository.autenticarVendedor("vendedor@tratohecho.cl", "pass123") } returns vendedor

        var ingresoExitoso = false
        viewModel.onIdentificadorChanged("vendedor@tratohecho.cl")
        viewModel.onPasswordChanged("pass123")

        viewModel.iniciarSesion { ingresoExitoso = true }

        assertTrue(ingresoExitoso)
        assertEquals("vendedor@tratohecho.cl", SessionManager.usuarioCorreo.value)
        assertEquals("Vendedor", SessionManager.rolActivo.value)
    }

    @Test
    fun `vendedor inexistente o clave erronea muestra error de autenticacion`() = runTest {
        coEvery { vendedorRepository.autenticarVendedor(any(), any()) } returns null

        var ingresoExitoso = false
        viewModel.onIdentificadorChanged("noexiste@tratohecho.cl")
        viewModel.onPasswordChanged("1234")

        viewModel.iniciarSesion { ingresoExitoso = true }

        assertFalse(ingresoExitoso)
        assertEquals("Correo o contraseña de vendedor incorrectos", viewModel.state.value.loginError)
    }
}