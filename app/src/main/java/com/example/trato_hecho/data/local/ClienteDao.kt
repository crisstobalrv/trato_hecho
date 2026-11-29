package com.example.trato_hecho.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.trato_hecho.data.model.ClienteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ClienteDao {
    // SIN la palabra 'suspend' y SIN retornar 'Long'
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertarCliente(cliente: ClienteEntity)

    @Query("SELECT * FROM clientes")
    fun obtenerTodosLosClientes(): Flow<List<ClienteEntity>>

    @Delete
    fun eliminarCliente(cliente: ClienteEntity)

    @Update
    fun actualizarCliente(cliente: ClienteEntity)

    @Query("SELECT * FROM clientes WHERE rut = :rut LIMIT 1")
    fun obtenerClientePorRut(rut: String): ClienteEntity?
}