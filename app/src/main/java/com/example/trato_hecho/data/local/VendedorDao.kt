package com.example.trato_hecho.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.trato_hecho.data.model.VendedorEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VendedorDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertarVendedor(vendedor: VendedorEntity)

    @Update
    fun actualizarVendedor(vendedor: VendedorEntity)

    @Delete
    fun eliminarVendedor(vendedor: VendedorEntity)

    @Query("SELECT * FROM vendedores")
    fun obtenerTodosLosVendedores(): Flow<List<VendedorEntity>>

    @Query("SELECT * FROM vendedores WHERE correo = :correo LIMIT 1")
    fun obtenerVendedorPorCorreo(correo: String): VendedorEntity?
}