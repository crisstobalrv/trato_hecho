package com.example.trato_hecho

import com.example.trato_hecho.data.local.ClienteDao
import com.example.trato_hecho.data.local.CotizacionDao
import com.example.trato_hecho.data.local.VendedorDao
import com.example.trato_hecho.data.model.ClienteDto
import com.example.trato_hecho.data.model.ClienteEntity
import com.example.trato_hecho.data.model.CotizacionDto
import com.example.trato_hecho.data.model.CotizacionEntity
import com.example.trato_hecho.data.model.VendedorDto
import com.example.trato_hecho.data.model.VendedorEntity
import com.example.trato_hecho.data.remote.ClientesApiService
import com.example.trato_hecho.data.remote.CotizacionesApiService
import com.example.trato_hecho.data.repository.ClienteRepository
import com.example.trato_hecho.data.repository.CotizacionRepository
import com.example.trato_hecho.data.repository.VendedorRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Response

class RepositoriosCrudTest {

    @Test
    fun `ClienteRepository envia cliente a Spring Boot y lo guarda en Room`() = runTest {
        val dao = mockk<ClienteDao>(relaxed = true)
        val api = mockk<ClientesApiService>()
        val cliente = ClienteEntity(rut = "12345678-9", nombre = "Cliente Test", correo = "test@test.cl")

        every { dao.obtenerClientePorRut("12345678-9") } returns null
        coEvery { api.crearCliente(any()) } returns ClienteDto(id = 1L, rut = cliente.rut, nombre = cliente.nombre, correo = cliente.correo)

        val repo = ClienteRepository(dao, api)
        repo.insertarCliente(cliente)

        coVerify(exactly = 1) { api.crearCliente(match { it.rut == "12345678-9" }) }
        verify(exactly = 1) { dao.insertarCliente(cliente) }
    }

    @Test
    fun `ClienteRepository mantiene respaldo local en Room si API falla`() = runTest {
        val dao = mockk<ClienteDao>(relaxed = true)
        val api = mockk<ClientesApiService>()
        val cliente = ClienteEntity(rut = "98765432-1", nombre = "Offline", correo = "off@test.cl")

        every { dao.obtenerClientePorRut("98765432-1") } returns null
        coEvery { api.crearCliente(any()) } throws RuntimeException("Servidor caído")

        val repo = ClienteRepository(dao, api)
        repo.insertarCliente(cliente)

        verify(exactly = 1) { dao.insertarCliente(cliente) }
    }

    @Test
    fun `ClienteRepository actualiza y elimina cliente en Spring Boot y Room`() = runTest {
        val dao = mockk<ClienteDao>(relaxed = true)
        val api = mockk<ClientesApiService>()
        val cliente = ClienteEntity(id = 1, rut = "12345678-9", nombre = "Editado", correo = "edit@test.cl")

        coEvery { api.listarClientes() } returns listOf(ClienteDto(id = 7L, rut = "12345678-9", nombre = "Original", correo = "orig@test.cl"))
        coEvery { api.actualizarCliente(7L, any()) } returns ClienteDto(id = 7L, rut = "12345678-9", nombre = "Editado", correo = "edit@test.cl")
        coEvery { api.eliminarCliente(7L) } returns Response.success(Unit)

        val repo = ClienteRepository(dao, api)
        repo.actualizarCliente(cliente)
        repo.eliminarCliente(cliente)

        coVerify(exactly = 1) { api.actualizarCliente(7L, match { it.nombre == "Editado" }) }
        verify(exactly = 1) { dao.actualizarCliente(cliente) }
        coVerify(exactly = 1) { api.eliminarCliente(7L) }
        verify(exactly = 1) { dao.eliminarCliente(cliente) }
    }

    @Test
    fun `CotizacionRepository crea actualiza y elimina en Spring Boot y Room`() = runTest {
        val dao = mockk<CotizacionDao>(relaxed = true)
        val api = mockk<CotizacionesApiService>()
        val local = CotizacionEntity(id = 0, clienteRut = "1-9", fecha = "2026-11-29", moneda = "CLP", subtotal = 1000.0, impuesto = 190.0, total = 1190.0, estado = "Borrador")
        val remoto = CotizacionDto(id = 10, clienteRut = "1-9", fecha = "2026-11-29", moneda = "CLP", subtotal = 1000.0, impuesto = 190.0, total = 1190.0, estado = "Borrador")
        val enviada = local.copy(id = 10, estado = "Enviada")

        coEvery { api.crearCotizacion(any()) } returns remoto
        coEvery { api.actualizarCotizacion(10, any()) } returns remoto.copy(estado = "Enviada")
        coEvery { api.eliminarCotizacion(10) } returns Response.success(Unit)

        val repo = CotizacionRepository(dao, api)
        repo.guardarCotizacion(local)
        repo.actualizarCotizacion(enviada)
        repo.eliminarCotizacion(enviada)

        coVerify(exactly = 1) { api.crearCotizacion(match { it.id == null }) }
        coVerify(exactly = 1) { api.actualizarCotizacion(10, match { it.estado == "Enviada" }) }
        coVerify(exactly = 1) { api.eliminarCotizacion(10) }
        verify(exactly = 1) { dao.eliminarCotizacion(enviada) }
    }

    @Test
    fun `VendedorRepository autentica correctamente contra datos sincronizados`() = runTest {
        val dao = mockk<VendedorDao>(relaxed = true)
        val api = mockk<ClientesApiService>()
        val vendedor = VendedorEntity("pedro@empresa.cl", "Pedro", "secreta")

        coEvery { api.listarVendedores() } returns listOf(VendedorDto(1L, "Pedro", "pedro@empresa.cl", "secreta"))
        every { dao.obtenerVendedorPorCorreo("pedro@empresa.cl") } returns vendedor

        val repo = VendedorRepository(dao, api)
        val valido = repo.autenticarVendedor("pedro@empresa.cl", "secreta")
        val invalido = repo.autenticarVendedor("pedro@empresa.cl", "incorrecta")

        assertNotNull(valido)
        assertNull(invalido)
    }
}