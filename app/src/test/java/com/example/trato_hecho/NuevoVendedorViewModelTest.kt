package com.example.trato_hecho

import com.example.trato_hecho.data.model.VendedorEntity
import com.example.trato_hecho.data.repository.VendedorRepository
import com.example.trato_hecho.ui.viewmodel.NuevoVendedorViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NuevoVendedorViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: VendedorRepository
    private lateinit var viewModel: NuevoVendedorViewModel

    @Before
    fun setup() {
        repository = mockk(relaxed = true)
        viewModel = NuevoVendedorViewModel(repository)
    }

    @Test
    fun `datos invalidos deshabilitan el guardado del vendedor`() {
        viewModel.onNombreChanged("")
        viewModel.onCorreoChanged("correo-malo")
        viewModel.onPasswordChanged("12")

        val state = viewModel.state.value
        assertNotNull(state.nombreError)
        assertNotNull(state.correoError)
        assertNotNull(state.passwordError)
        assertFalse(state.isFormValid)
    }

    @Test
    fun `guardarVendedor nuevo normaliza correo e inserta en repositorio`() = runTest {
        viewModel.onNombreChanged("Ana Torres")
        viewModel.onCorreoChanged("ANA@TRATOHECHO.CL")
        viewModel.onPasswordChanged("clave2026")

        var guardado = false
        viewModel.guardarVendedor { guardado = true }

        assertTrue(guardado)
        coVerify(exactly = 1) {
            repository.insertarVendedor(
                match { it.correo == "ana@tratohecho.cl" && it.nombre == "Ana Torres" }
            )
        }
    }

    @Test
    fun `cargarVendedor y guardar ejecuta actualizarVendedor`() = runTest {
        val existente = VendedorEntity("ana@tratohecho.cl", "Ana Torres", "1234")
        coEvery { repository.obtenerVendedorPorCorreo("ana@tratohecho.cl") } returns existente

        viewModel.cargarVendedor("ana@tratohecho.cl")
        assertTrue(viewModel.state.value.esEdicion)

        viewModel.onNombreChanged("Ana Torres Silva")
        viewModel.guardarVendedor {}

        coVerify(exactly = 1) {
            repository.actualizarVendedor(match { it.nombre == "Ana Torres Silva" })
        }
    }
}