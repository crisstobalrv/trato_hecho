package com.example.trato_hecho.data.remote

import com.example.trato_hecho.data.model.ClienteDto
import com.example.trato_hecho.data.model.VendedorDto
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ClientesApiService {

    // Endpoints de Clientes
    @GET("api/clientes")
    suspend fun listarClientes(): List<ClienteDto>

    @POST("api/clientes")
    suspend fun crearCliente(@Body cliente: ClienteDto): ClienteDto

    @PUT("api/clientes/{id}")
    suspend fun actualizarCliente(@Path("id") id: Long, @Body cliente: ClienteDto): ClienteDto

    @DELETE("api/clientes/{id}")
    suspend fun eliminarCliente(@Path("id") id: Long): Response<Unit>

    // Endpoints de Vendedores
    @GET("api/vendedores")
    suspend fun listarVendedores(): List<VendedorDto>

    @POST("api/vendedores")
    suspend fun crearVendedor(@Body vendedor: VendedorDto): VendedorDto

    @PUT("api/vendedores/{id}")
    suspend fun actualizarVendedor(@Path("id") id: Long, @Body vendedor: VendedorDto): VendedorDto

    @DELETE("api/vendedores/{id}")
    suspend fun eliminarVendedor(@Path("id") id: Long): Response<Unit>
}

object ClientesRetrofitClient {
    private const val BASE_URL = "http://localhost:8081/"

    val instance: ClientesApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ClientesApiService::class.java)
    }
}