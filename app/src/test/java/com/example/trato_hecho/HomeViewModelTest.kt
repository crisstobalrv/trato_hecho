package com.example.trato_hecho

import com.example.trato_hecho.data.local.SessionManager
import com.example.trato_hecho.data.model.ClienteEntity
import com.example.trato_hecho.data.model.CotizacionEntity
import com.example.trato_hecho.data.model.IndicadorDetalle
import com.example.trato_hecho.data.model.IndicadoresResponse
import com.example.trato_hecho.data.model.VendedorEntity
import com.example.trato_hecho.data.repository.ClienteRepository
import com.example.trato_hecho.data.repository.CotizacionRepository
import com.example.trato_hecho.data.repository.IndicadoresRepository
import com.example.trato_hecho.data.repository.VendedorRepository
import com.example.trato_hecho.ui.viewmodel.HomeViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var clienteRepo: ClienteRepository
    private lateinit var cotizacionRepo: CotizacionRepository
    private lateinit var vendedorRepo: VendedorRepository
    private lateinit var indicadoresRepo: IndicadoresRepository

    @Before
    fun setup() {
        SessionManager.iniciarSesion("admin", "Administrador")
        SessionManager.actualizarIva(19.0)

        clienteRepo = mockk()
        cotizacionRepo = mockk()
        vendedorRepo = mockk()
        indicadoresRepo = mockk()

        every { clienteRepo.obtenerClientes() } returns flowOf(
            listOf(
                ClienteEntity(rut = "1-9", nombre = "Empresa A", correo = "a@a.cl"),
                ClienteEntity(rut = "2-7", nombre = "Empresa B", correo = "b@b.cl")
            )
        )
        every { cotizacionRepo.obtenerCotizaciones() } returns flowOf(
            listOf(
                CotizacionEntity(id = 1, clienteRut = "1-9", fecha = "2026-11-21", moneda = "CLP", subtotal = 100.0, impuesto = 19.0, total = 119.0, estado = "Borrador"),
                CotizacionEntity(id = 2, clienteRut = "2-7", fecha = "2026-11-21", moneda = "CLP", subtotal = 200.0, impuesto = 38.0, total = 238.0, estado = "Enviada")
            )
        )
        every { vendedorRepo.obtenerVendedores() } returns flowOf(
            listOf(
                VendedorEntity(correo = "v1@empresa.cl", nombre = "Vendedor 1", password = "1234")
            )
        )
    }

    @Test
    fun `combina contadores de Room e indicadores exitosos de API externa`() = runTest {
        coEvery { indicadoresRepo.obtenerIndicadores() } returns Result.success(
            IndicadoresResponse(
                uf = IndicadorDetalle(valor = 38000.5),
                dolar = IndicadorDetalle(valor = 950.0)
            )
        )

        val viewModel = HomeViewModel(clienteRepo, cotizacionRepo, vendedorRepo, indicadoresRepo)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect()
        }

        val state = viewModel.state.value
        assertEquals(1, state.totalVendedores)
        assertEquals(2, state.totalClientes)
        assertEquals(2, state.totalCotizaciones)
        assertEquals(1, state.cotizacionesBorrador)
        assertEquals(1, state.cotizacionesEnviadas)
        assertEquals("$38000.5 CLP", state.valorUf)
        assertEquals("$950.0 CLP", state.valorDolar)
        assertNull(state.errorIndicadores)
    }

    @Test
    fun `maneja fallo de red en API externa y valida rango de IVA`() = runTest {
        coEvery { indicadoresRepo.obtenerIndicadores() } returns Result.failure(RuntimeException("Sin red"))

        val viewModel = HomeViewModel(clienteRepo, cotizacionRepo, vendedorRepo, indicadoresRepo)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect()
        }

        val state = viewModel.state.value
        assertEquals("Sin conexión", state.valorUf)
        assertNotNull(state.errorIndicadores)

        assertFalse(viewModel.actualizarIva(-5.0))
        assertFalse(viewModel.actualizarIva(120.0))
        assertTrue(viewModel.actualizarIva(21.0))
        assertEquals(21.0, SessionManager.ivaPorcentaje.value, 0.01)
    }
}