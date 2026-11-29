package com.example.trato_hecho.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vendedores")
data class VendedorEntity(
    @PrimaryKey val correo: String,
    val nombre: String,
    val password: String
)