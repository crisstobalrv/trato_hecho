package com.example.trato_hecho

import com.example.trato_hecho.data.model.ClienteEntity
import com.example.trato_hecho.data.repository.ClienteRepository
import com.example.trato_hecho.ui.viewmodel.NuevoClienteViewModel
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
class NuevoClienteViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: ClienteRepository
    private lateinit var viewModel: NuevoClienteViewModel

    @Before
    fun setup() {
        repository = mockk(relaxed = true)
        viewModel = NuevoClienteViewModel(repository)
    }

    @Test
    fun `datos vacios o correo invalido deshabilitan guardado de cliente`() {
        viewModel.onRutChanged("")
        viewModel.onNombreChanged("")
        viewModel.onCorreoChanged("correo-invalido")

        assertFalse(viewModel.state.value.isFormValid)
    }

    @Test
    fun `guardarCliente nuevo inserta en repositorio`() = runTest {
        viewModel.onRutChanged("76543210-K")
        viewModel.onNombreChanged("Constructora Sur")
        viewModel.onCorreoChanged("contacto@sur.cl")

        var guardado = false
        viewModel.guardarCliente { guardado = true }

        assertTrue(guardado)
        coVerify(exactly = 1) {
            repository.insertarCliente(match { it.rut == "76543210-K" && it.nombre == "Constructora Sur" })
        }
    }

    @Test
    fun `cargarCliente y guardar ejecuta actualizarCliente en modo edicion`() = runTest {
        val existente = ClienteEntity(
            id = 2,
            rut = "76543210-K",
            nombre = "Constructora Sur",
            correo = "contacto@sur.cl"
        )
        coEvery { repository.obtenerClientePorRut("76543210-K") } returns existente

        viewModel.cargarCliente("76543210-K")
        assertTrue(viewModel.state.value.esEdicion)

        viewModel.onNombreChanged("Constructora Sur SpA")
        viewModel.guardarCliente {}

        coVerify(exactly = 1) {
            repository.actualizarCliente(match { it.rut == "76543210-K" && it.nombre == "Constructora Sur SpA" })
        }
    }
}