package com.example.trato_hecho.ui.navigation

sealed class Routes(val route: String) {
    object Login : Routes("login")
    object Home : Routes("home")
    object Vendedores : Routes("vendedores")
    object NuevoVendedor : Routes("nuevo_vendedor")
    object Clientes : Routes("clientes")
    object NuevoCliente : Routes("nuevo_cliente")
    object Cotizaciones : Routes("cotizaciones")
    object NuevaCotizacion : Routes("nueva_cotizacion")
}