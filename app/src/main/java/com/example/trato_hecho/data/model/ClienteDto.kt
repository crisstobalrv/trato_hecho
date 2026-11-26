package com.example.trato_hecho.data.model

data class ClienteDto(
    val id: Long? = null,
    val rut: String,
    val nombre: String,
    val correo: String,
    val latitud: Double? = null,
    val longitud: Double? = null
)