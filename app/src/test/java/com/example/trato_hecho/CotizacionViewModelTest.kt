package com.example.trato_hecho

import com.example.trato_hecho.data.local.SessionManager
import com.example.trato_hecho.data.model.CotizacionEntity
import com.example.trato_hecho.data.repository.CotizacionRepository
import com.example.trato_hecho.ui.viewmodel.CotizacionViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CotizacionViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: CotizacionRepository
    private lateinit var viewModel: CotizacionViewModel

    @Before
    fun setup() {
        SessionManager.actualizarIva(19.0)
        repository = mockk(relaxed = true)
        viewModel = CotizacionViewModel(repository)
    }

    @Test
    fun `monto negativo o no numerico invalida el formulario`() {
        viewModel.onClienteRutChanged("12345678-9")
        viewModel.onSubtotalChanged("-500")

        assertEquals("El monto debe ser mayor a 0", viewModel.state.value.subtotalError)
        assertFalse(viewModel.state.value.isFormValid)

        viewModel.onSubtotalChanged("abc")
        assertEquals("Ingrese un número válido", viewModel.state.value.subtotalError)
        assertFalse(viewModel.state.value.isFormValid)
    }

    @Test
    fun `guardarCotizacion nueva calcula IVA vigente y llama a guardarCotizacion en repositorio`() = runTest {
        SessionManager.actualizarIva(19.0)
        val slotCotizacion = slot<CotizacionEntity>()
        coEvery { repository.guardarCotizacion(capture(slotCotizacion)) } returns Unit

        viewModel.onClienteRutChanged("76123456-0")
        viewModel.onSubtotalChanged("10000")
        viewModel.onMonedaChanged("CLP")

        var callbackEjecutado = false
        viewModel.guardarCotizacion { callbackEjecutado = true }

        assertTrue(callbackEjecutado)
        coVerify(exactly = 1) { repository.guardarCotizacion(any()) }
        assertEquals(10000.0, slotCotizacion.captured.subtotal, 0.01)
        assertEquals(1900.0, slotCotizacion.captured.impuesto, 0.01)
        assertEquals(11900.0, slotCotizacion.captured.total, 0.01)
        assertEquals("Borrador", slotCotizacion.captured.estado)
    }

    @Test
    fun `cargarCotizacion y guardar ejecuta actualizarCotizacion en modo edicion`() = runTest {
        val existente = CotizacionEntity(
            id = 5,
            clienteRut = "11222333-4",
            fecha = "2026-11-21",
            moneda = "UF",
            subtotal = 50.0,
            impuesto = 9.5,
            total = 59.5,
            estado = "Borrador"
        )
        coEvery { repository.obtenerCotizacionPorId(5) } returns existente

        viewModel.cargarCotizacion(5)
        assertEquals(5, viewModel.state.value.id)
        assertEquals("11222333-4", viewModel.state.value.clienteRut)

        viewModel.onSubtotalChanged("100")
        viewModel.guardarCotizacion {}

        coVerify(exactly = 1) { repository.actualizarCotizacion(match { it.id == 5 && it.subtotal == 100.0 }) }
    }
}