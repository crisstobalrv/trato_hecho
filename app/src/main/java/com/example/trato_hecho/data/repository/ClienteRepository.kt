package com.example.trato_hecho.data.repository

import android.util.Log
import com.example.trato_hecho.data.local.ClienteDao
import com.example.trato_hecho.data.model.ClienteDto
import com.example.trato_hecho.data.model.ClienteEntity
import com.example.trato_hecho.data.remote.ClientesApiService
import com.example.trato_hecho.data.remote.ClientesRetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class ClienteRepository(
    private val clienteDao: ClienteDao,
    private val apiService: ClientesApiService = ClientesRetrofitClient.instance
) {

    fun obtenerClientes(): Flow<List<ClienteEntity>> {
        return clienteDao.obtenerTodosLosClientes()
    }

    suspend fun obtenerClientePorRut(rut: String): ClienteEntity? {
        return withContext(Dispatchers.IO) {
            clienteDao.obtenerClientePorRut(rut)
        }
    }

    suspend fun sincronizarClientes() {
        withContext(Dispatchers.IO) {
            try {
                val remotos = apiService.listarClientes()
                remotos.forEach { dto ->
                    val existente = clienteDao.obtenerClientePorRut(dto.rut)
                    if (existente != null) {
                        clienteDao.actualizarCliente(
                            existente.copy(
                                nombre = dto.nombre,
                                correo = dto.correo
                            )
                        )
                    } else {
                        clienteDao.insertarCliente(
                            ClienteEntity(
                                rut = dto.rut,
                                nombre = dto.nombre,
                                correo = dto.correo
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e("API_SYNC", "Error al sincronizar clientes: ${e.message}", e)
            }
        }
    }

    suspend fun insertarCliente(cliente: ClienteEntity) {
        withContext(Dispatchers.IO) {
            try {
                apiService.crearCliente(
                    ClienteDto(
                        rut = cliente.rut,
                        nombre = cliente.nombre,
                        correo = cliente.correo
                    )
                )
                Log.d("API_SYNC", "Cliente enviado a Spring Boot: ${cliente.rut}")
            } catch (e: Exception) {
                Log.e("API_SYNC", "Error al enviar cliente a Spring Boot: ${e.message}", e)
            }

            val existente = clienteDao.obtenerClientePorRut(cliente.rut)
            if (existente != null) {
                clienteDao.actualizarCliente(cliente.copy(id = existente.id))
            } else {
                clienteDao.insertarCliente(cliente)
            }
        }
    }

    suspend fun actualizarCliente(cliente: ClienteEntity) {
        withContext(Dispatchers.IO) {
            try {
                val remoto = apiService.listarClientes().find { it.rut == cliente.rut }
                val dto = ClienteDto(
                    id = remoto?.id,
                    rut = cliente.rut,
                    nombre = cliente.nombre,
                    correo = cliente.correo,
                    latitud = remoto?.latitud,
                    longitud = remoto?.longitud
                )
                if (remoto?.id != null) {
                    apiService.actualizarCliente(remoto.id, dto)
                    Log.d("API_SYNC", "Cliente actualizado en Spring Boot: ${cliente.rut}")
                } else {
                    apiService.crearCliente(dto)
                    Log.d("API_SYNC", "Cliente sincronizado en Spring Boot al editar: ${cliente.rut}")
                }
            } catch (e: Exception) {
                Log.e("API_SYNC", "Error al actualizar cliente en Spring Boot: ${e.message}", e)
            }
            clienteDao.actualizarCliente(cliente)
        }
    }

    suspend fun guardarCliente(cliente: ClienteEntity) {
        insertarCliente(cliente)
    }

    suspend fun eliminarCliente(cliente: ClienteEntity) {
        withContext(Dispatchers.IO) {
            try {
                val remoto = apiService.listarClientes().find { it.rut == cliente.rut }
                if (remoto?.id != null) {
                    apiService.eliminarCliente(remoto.id)
                }
            } catch (e: Exception) {
                Log.e("API_SYNC", "Error al eliminar cliente en Spring Boot: ${e.message}", e)
            }
            clienteDao.eliminarCliente(cliente)
        }
    }
}