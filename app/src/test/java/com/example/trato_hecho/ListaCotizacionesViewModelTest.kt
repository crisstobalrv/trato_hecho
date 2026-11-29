package com.example.trato_hecho

import com.example.trato_hecho.data.model.CotizacionEntity
import com.example.trato_hecho.data.repository.CotizacionRepository
import com.example.trato_hecho.ui.viewmodel.ListaCotizacionesViewModel
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ListaCotizacionesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: CotizacionRepository
    private lateinit var viewModel: ListaCotizacionesViewModel

    @Before
    fun setup() {
        repository = mockk(relaxed = true)
        every { repository.obtenerCotizaciones() } returns flowOf(emptyList())
        viewModel = ListaCotizacionesViewModel(repository)
    }

    @Test
    fun `marcarComoEnviada cambia estado a Enviada y actualiza en repositorio`() = runTest {
        val borrador = CotizacionEntity(
            id = 3,
            clienteRut = "76123456-0",
            fecha = "2026-11-29",
            moneda = "CLP",
            subtotal = 50000.0,
            impuesto = 9500.0,
            total = 59500.0,
            estado = "Borrador"
        )

        viewModel.marcarComoEnviada(borrador)

        coVerify(exactly = 1) {
            repository.actualizarCotizacion(match { it.id == 3 && it.estado == "Enviada" })
        }
    }

    @Test
    fun `eliminarCotizacion delega borrado al repositorio`() = runTest {
        val cotizacion = CotizacionEntity(
            id = 4,
            clienteRut = "11222333-4",
            fecha = "2026-11-29",
            moneda = "UF",
            subtotal = 10.0,
            impuesto = 1.9,
            total = 11.9,
            estado = "Borrador"
        )

        viewModel.eliminarCotizacion(cotizacion)

        coVerify(exactly = 1) { repository.eliminarCotizacion(cotizacion) }
    }
}