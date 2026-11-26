package com.example.trato_hecho.data.model

data class CotizacionDto(
    val id: Int? = null,
    val clienteRut: String,
    val fecha: String,
    val moneda: String,
    val subtotal: Double,
    val impuesto: Double,
    val total: Double,
    val estado: String
)