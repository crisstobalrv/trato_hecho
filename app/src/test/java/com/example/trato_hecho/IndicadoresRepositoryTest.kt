package com.example.trato_hecho

import com.example.trato_hecho.data.model.IndicadorDetalle
import com.example.trato_hecho.data.model.IndicadoresResponse
import com.example.trato_hecho.data.remote.RetrofitService
import com.example.trato_hecho.data.repository.IndicadoresRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class IndicadoresRepositoryTest {

    @Test
    fun `obtenerIndicadores retorna Result success cuando Retrofit responde`() = runTest {
        val mockService = mockk<RetrofitService>()
        val esperado = IndicadoresResponse(
            uf = IndicadorDetalle(valor = 38100.0),
            dolar = IndicadorDetalle(valor = 945.0)
        )
        coEvery { mockService.obtenerIndicadores() } returns esperado

        val repository = IndicadoresRepository(mockService)
        val resultado = repository.obtenerIndicadores()

        assertTrue(resultado.isSuccess)
        assertEquals(38100.0, resultado.getOrNull()?.uf?.valor ?: 0.0, 0.01)
    }

    @Test
    fun `obtenerIndicadores retorna Result failure cuando ocurre excepcion de red`() = runTest {
        val mockService = mockk<RetrofitService>()
        coEvery { mockService.obtenerIndicadores() } throws RuntimeException("Timeout")

        val repository = IndicadoresRepository(mockService)
        val resultado = repository.obtenerIndicadores()

        assertTrue(resultado.isFailure)
    }
}