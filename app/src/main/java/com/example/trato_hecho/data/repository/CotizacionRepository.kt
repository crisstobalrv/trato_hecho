package com.example.trato_hecho.data.repository

import android.util.Log
import com.example.trato_hecho.data.local.CotizacionDao
import com.example.trato_hecho.data.model.CotizacionDto
import com.example.trato_hecho.data.model.CotizacionEntity
import com.example.trato_hecho.data.remote.CotizacionesApiService
import com.example.trato_hecho.data.remote.CotizacionesRetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import retrofit2.HttpException

class CotizacionRepository(
    private val cotizacionDao: CotizacionDao,
    private val apiService: CotizacionesApiService = CotizacionesRetrofitClient.instance
) {

    fun obtenerCotizaciones(): Flow<List<CotizacionEntity>> {
        return cotizacionDao.obtenerTodasLasCotizaciones()
    }

    suspend fun sincronizarCotizaciones() {
        withContext(Dispatchers.IO) {
            try {
                val remotas = apiService.listarCotizaciones()
                remotas.forEach { dto ->
                    cotizacionDao.insertarCotizacion(dto.toEntity())
                }
            } catch (e: Exception) {
                Log.e("API_SYNC", "Error al sincronizar cotizaciones: ${e.message}", e)
            }
        }
    }

    suspend fun guardarCotizacion(cotizacion: CotizacionEntity) {
        withContext(Dispatchers.IO) {
            val entidadFinal = try {
                val creada = apiService.crearCotizacion(cotizacion.toDto(idOverride = null))
                Log.d("API_SYNC", "Cotización enviada a Spring Boot: ID ${creada.id}")
                creada.toEntity()
            } catch (e: Exception) {
                Log.e("API_SYNC", "Error al enviar cotización a Spring Boot: ${e.message}", e)
                cotizacion
            }
            cotizacionDao.insertarCotizacion(entidadFinal)
        }
    }

    suspend fun actualizarCotizacion(cotizacion: CotizacionEntity) {
        withContext(Dispatchers.IO) {
            val entidadFinal = try {
                val actualizada = apiService.actualizarCotizacion(
                    cotizacion.id,
                    cotizacion.toDto()
                )
                Log.d("API_SYNC", "Cotización actualizada en Spring Boot: ID ${actualizada.id}")
                actualizada.toEntity()
            } catch (e: HttpException) {
                if (e.code() == 404) {
                    try {
                        val creada = apiService.crearCotizacion(cotizacion.toDto(idOverride = null))
                        Log.d("API_SYNC", "Borrador previo sincronizado en Spring Boot: ID ${creada.id}")
                        creada.toEntity()
                    } catch (inner: Exception) {
                        Log.e("API_SYNC", "Error al crear cotización tras 404: ${inner.message}", inner)
                        cotizacion
                    }
                } else {
                    Log.e("API_SYNC", "Error HTTP al actualizar cotización: ${e.message}", e)
                    cotizacion
                }
            } catch (e: Exception) {
                Log.e("API_SYNC", "Error al actualizar cotización en Spring Boot: ${e.message}", e)
                cotizacion
            }

            if (entidadFinal.id != cotizacion.id) {
                cotizacionDao.eliminarCotizacion(cotizacion)
                cotizacionDao.insertarCotizacion(entidadFinal)
            } else {
                cotizacionDao.actualizarCotizacion(entidadFinal)
            }
        }
    }

    suspend fun obtenerCotizacionPorId(id: Int): CotizacionEntity? {
        return withContext(Dispatchers.IO) {
            cotizacionDao.obtenerCotizacionPorId(id)
        }
    }

    suspend fun eliminarCotizacion(cotizacion: CotizacionEntity) {
        withContext(Dispatchers.IO) {
            try {
                apiService.eliminarCotizacion(cotizacion.id)
            } catch (e: Exception) {
                Log.e("API_SYNC", "Error al eliminar cotización en Spring Boot: ${e.message}", e)
            }
            cotizacionDao.eliminarCotizacion(cotizacion)
        }
    }

    private fun CotizacionEntity.toDto(idOverride: Int? = this.id): CotizacionDto {
        return CotizacionDto(
            id = idOverride,
            clienteRut = clienteRut,
            fecha = fecha,
            moneda = moneda,
            subtotal = subtotal,
            impuesto = impuesto,
            total = total,
            estado = estado
        )
    }

    private fun CotizacionDto.toEntity(): CotizacionEntity {
        return CotizacionEntity(
            id = id ?: 0,
            clienteRut = clienteRut,
            fecha = fecha,
            moneda = moneda,
            subtotal = subtotal,
            impuesto = impuesto,
            total = total,
            estado = estado
        )
    }
}