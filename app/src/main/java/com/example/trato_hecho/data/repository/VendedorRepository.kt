package com.example.trato_hecho.data.repository

import android.util.Log
import com.example.trato_hecho.data.local.VendedorDao
import com.example.trato_hecho.data.model.VendedorDto
import com.example.trato_hecho.data.model.VendedorEntity
import com.example.trato_hecho.data.remote.ClientesApiService
import com.example.trato_hecho.data.remote.ClientesRetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class VendedorRepository(
    private val vendedorDao: VendedorDao,
    private val apiService: ClientesApiService = ClientesRetrofitClient.instance
) {

    fun obtenerVendedores(): Flow<List<VendedorEntity>> {
        return vendedorDao.obtenerTodosLosVendedores()
    }

    suspend fun obtenerVendedorPorCorreo(correo: String): VendedorEntity? {
        return withContext(Dispatchers.IO) {
            vendedorDao.obtenerVendedorPorCorreo(correo)
        }
    }

    suspend fun sincronizarVendedores() {
        withContext(Dispatchers.IO) {
            try {
                val remotos = apiService.listarVendedores()
                remotos.forEach { dto ->
                    vendedorDao.insertarVendedor(
                        VendedorEntity(
                            correo = dto.correo,
                            nombre = dto.nombre,
                            password = dto.password
                        )
                    )
                }
            } catch (e: Exception) {
                Log.e("API_SYNC", "Error al sincronizar vendedores: ${e.message}", e)
            }
        }
    }

    suspend fun insertarVendedor(vendedor: VendedorEntity) {
        withContext(Dispatchers.IO) {
            try {
                apiService.crearVendedor(
                    VendedorDto(
                        nombre = vendedor.nombre,
                        correo = vendedor.correo,
                        password = vendedor.password
                    )
                )
                Log.d("API_SYNC", "Vendedor enviado a Spring Boot: ${vendedor.correo}")
            } catch (e: Exception) {
                Log.e("API_SYNC", "Error al crear vendedor en Spring Boot: ${e.message}", e)
            }
            vendedorDao.insertarVendedor(vendedor)
        }
    }

    suspend fun actualizarVendedor(vendedor: VendedorEntity) {
        withContext(Dispatchers.IO) {
            try {
                val remoto = apiService.listarVendedores().find { it.correo == vendedor.correo }
                val dto = VendedorDto(
                    id = remoto?.id,
                    nombre = vendedor.nombre,
                    correo = vendedor.correo,
                    password = vendedor.password
                )
                if (remoto?.id != null) {
                    apiService.actualizarVendedor(remoto.id, dto)
                    Log.d("API_SYNC", "Vendedor actualizado en Spring Boot: ${vendedor.correo}")
                } else {
                    apiService.crearVendedor(dto)
                }
            } catch (e: Exception) {
                Log.e("API_SYNC", "Error al actualizar vendedor en Spring Boot: ${e.message}", e)
            }
            vendedorDao.actualizarVendedor(vendedor)
        }
    }

    suspend fun eliminarVendedor(vendedor: VendedorEntity) {
        withContext(Dispatchers.IO) {
            try {
                val remoto = apiService.listarVendedores().find { it.correo == vendedor.correo }
                if (remoto?.id != null) {
                    apiService.eliminarVendedor(remoto.id)
                }
            } catch (e: Exception) {
                Log.e("API_SYNC", "Error al eliminar vendedor en Spring Boot: ${e.message}", e)
            }
            vendedorDao.eliminarVendedor(vendedor)
        }
    }

    suspend fun autenticarVendedor(correo: String, password: String): VendedorEntity? {
        sincronizarVendedores()
        return withContext(Dispatchers.IO) {
            val vendedor = vendedorDao.obtenerVendedorPorCorreo(correo.trim().lowercase())
                ?: vendedorDao.obtenerVendedorPorCorreo(correo.trim())
            if (vendedor != null && vendedor.password == password) {
                vendedor
            } else {
                null
            }
        }
    }
}